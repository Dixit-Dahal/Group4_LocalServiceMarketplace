package controller;

import com.github.sarxos.webcam.Webcam;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Isolate the native driver so a stalled camera can be stopped safely. */
interface CameraFeed extends AutoCloseable {
    BufferedImage next() throws IOException;
    void close();
}

public final class CameraWorker implements CameraFeed {
    private final java.util.concurrent.atomic.AtomicBoolean closed=new java.util.concurrent.atomic.AtomicBoolean();
    private final Process process;
    private final DataInputStream frames;

    public CameraWorker() throws IOException {
        String java=Path.of(System.getProperty("java.home"),"bin","java").toString();
        var builder=new ProcessBuilder(java,"--enable-native-access=ALL-UNNAMED","-cp",
                System.getProperty("java.class.path"),CameraWorker.class.getName(),"preview");
        builder.redirectError(ProcessBuilder.Redirect.DISCARD);
        process=builder.start();
        frames=new DataInputStream(process.getInputStream());
    }

    public BufferedImage next() throws IOException {
        int size=frames.readInt();
        if (size==0) throw new IOException("No camera detected. Connect a webcam or choose Upload Photo.");
        if (size==-1) throw new SecurityException();
        if (size<1 || size>Avatar.LIMIT) throw new EOFException();
        return Avatar.decode(frames.readNBytes(size));
    }

    public void close() {
        if (!closed.compareAndSet(false,true)) return;
        try { process.getOutputStream().close(); } catch (IOException ignored) {}
        java.util.concurrent.CompletableFuture.runAsync(()->{
            if (process.isAlive()) process.destroyForcibly();
        }, java.util.concurrent.CompletableFuture.delayedExecutor(750,java.util.concurrent.TimeUnit.MILLISECONDS));
    }

    public static void main(String[] args) throws IOException {
        if (args.length!=1 || !"preview".equals(args[0])) return;
        var stream=new DataOutputStream(System.out);
        System.setOut(System.err);
        ImageIO.setUseCache(false);
        Webcam camera=null;
        try {
            camera=Webcam.getDefault();
            if (camera==null) { stream.writeInt(0); return; }
            if (!camera.open()) throw new IOException();
            Thread parent=new Thread(()->{
                try { System.in.read(); } catch (IOException ignored) {}
                System.exit(0);
            });
            parent.setDaemon(true);
            parent.start();
            while (true) {
                var image=camera.getImage();
                if (image!=null) {
                    var bytes=new ByteArrayOutputStream();
                    ImageIO.write(image,"png",bytes);
                    stream.writeInt(bytes.size());
                    bytes.writeTo(stream);
                    stream.flush();
                }
                Thread.sleep(85);
            }
        } catch (SecurityException denied) {
            stream.writeInt(-1);
        } catch (Exception | LinkageError failure) {
            stream.writeInt(-2);
        } finally {
            stream.flush();
            if (camera!=null) camera.close();
        }
    }
}
