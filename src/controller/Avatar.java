package controller;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

/** Only a small re-encoded thumbnail leaves the photo editor. */
final class Avatar {
    static final int LIMIT = 5 * 1024 * 1024;

    static byte[] upload(File file) throws IOException {
        if (!file.isFile() || !file.getName().matches("(?i).+\\.(png|jpe?g)") || file.length()>LIMIT)
            throw new IOException();
        try (InputStream in = new FileInputStream(file)) {
            return encode(decode(in.readNBytes(LIMIT+1)));
        }
    }

    static BufferedImage decode(byte[] bytes) throws IOException {
        if (bytes.length>LIMIT) throw new IOException();
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException();
            var reader = readers.next();
            try {
                reader.setInput(input,true,true);
                int w=reader.getWidth(0), h=reader.getHeight(0);
                if (!reader.getFormatName().matches("(?i)jpeg|png") || w<1 || h<1 ||
                        w>16384 || h>16384 || (long)w*h>16_000_000) throw new IOException();
                boolean[] corrupt={false};
                reader.addIIOReadWarningListener((r,warning)->corrupt[0]=true);
                BufferedImage image=reader.read(0);
                if (corrupt[0]) throw new IOException();
                return image;
            } finally { reader.dispose(); }
        }
    }

    static BufferedImage circle(BufferedImage image,int size) {
        int w=image.getWidth(), h=image.getHeight(), side=Math.min(w,h);
        int x=(w-side)/2, y=(h-side)/2;
        var result=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=result.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.fill(new Ellipse2D.Double(0,0,size,size));
            g.setComposite(AlphaComposite.SrcIn);
            g.drawImage(image,0,0,size,size,x,y,x+side,y+side,null);
        } finally { g.dispose(); }
        return result;
    }

    static byte[] encode(BufferedImage image) throws IOException {
        var out=new ByteArrayOutputStream();
        ImageIO.write(circle(image,160),"png",out);
        return out.toByteArray();
    }
}
