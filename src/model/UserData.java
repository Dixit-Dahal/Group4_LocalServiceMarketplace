package model;

import java.util.Arrays;
import java.util.Locale;

public final class UserData implements AutoCloseable {
    private final String username;
    private final String email;
    private final char[] password;

    public UserData(String name, String email, char[] password) {
        this.username = name.strip();
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password.clone();
    }

    public void validate(char[] repeat, boolean accepted) {
        if (username.length() > 120 || username.contains("<") || !username.matches(".*\\p{L}.*"))
            throw new IllegalArgumentException("Enter your full name.");
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || email.length() > 254)
            throw new IllegalArgumentException("Enter a valid email.");
        if (password.length < 8 || password.length > 256 ||
                java.nio.CharBuffer.wrap(password).chars().allMatch(Character::isWhitespace))
            throw new IllegalArgumentException("Use 8 to 256 characters, including a non-space character.");
        if (!Arrays.equals(password, repeat)) throw new IllegalArgumentException("Passwords do not match.");
        if (!accepted) throw new IllegalArgumentException("Please accept the terms and privacy policy.");
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public char[] copyPassword() { return password.clone(); }
    @Override public void close() { Arrays.fill(password, '\0'); }
}