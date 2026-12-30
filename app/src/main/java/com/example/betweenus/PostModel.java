package com.example.betweenus;

public class PostModel {

    private String id;
    private String text;
    private String authorName;
    private boolean edited;

    public PostModel() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public String getAuthorName() {
        return authorName;
    }

    public boolean isEdited() {
        return edited;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }
}