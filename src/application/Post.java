package application;

import java.time.LocalDateTime;

public class Post {
    private int id;
    private String content;
    private LocalDateTime dateTime;
    private String username;

    public Post(int id, String content, LocalDateTime dateTime, String username) {
        this.id = id;
        this.content = content;
        this.dateTime = dateTime;
        this.username = username;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
