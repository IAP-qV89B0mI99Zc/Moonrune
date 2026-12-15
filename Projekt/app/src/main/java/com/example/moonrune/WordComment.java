package com.example.moonrune;
import com.google.gson.annotations.SerializedName;

//Class for a WordContent and what this object contains
public class WordComment {

    @SerializedName("username")
    private String username;

    @SerializedName("text")
    private String text;


    public WordComment(String id, String text) {
        this.username = id;
        this.text = text;
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
