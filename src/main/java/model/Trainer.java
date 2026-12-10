package model;

public class Trainer {

    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String avatarUrl;
    private String bio;
    private int xp;
    private int level;

    public Trainer(String username, String email) {
        this.username = username;
        this.email = email;
        this.xp = 0;
        this.level = 1;
    }

    public Trainer(String username, String email, String passwordHash) {
        this(username, email);
        this.passwordHash = passwordHash;
    }

    public Trainer(int id, String username, String email,
                   String passwordHash, String avatarUrl,
                   String bio, int xp, int level) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.xp = xp;
        this.level = level;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getBio() {
        return bio;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public int getXp() {
        return xp;
    }

    public int getLevel() {
        return level;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public void updateProgress(int xp, int level) {
        this.xp = xp;
        this.level = level;
    }

}