package models;

public class User {
    private int    userId;
    private String username;
    private String password;
    private String role;

    public User() {}

    public User(int userId, String username, String password, String role) {
        this.userId   = userId;
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    public int    getUserId()   { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }

    public void setUserId(int userId)       { this.userId   = userId; }
    public void setUsername(String u)       { this.username = u; }
    public void setPassword(String p)       { this.password = p; }
    public void setRole(String role)        { this.role     = role; }

    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }

    @Override public String toString() { return username; }
}
