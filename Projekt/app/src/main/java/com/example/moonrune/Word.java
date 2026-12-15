package com.example.moonrune;

import com.google.gson.annotations.SerializedName;


//Class for a Word Object, containing its contents
public class Word {
    @Override
    public String toString() {
        return "Word{" +
                "id=" + id +
                ", likes=" + likes +
                ", meaning='" + meaning + '\'' +
                ", naughty='" + naughty + '\'' +
                ", pronunciation='" + pronunciation + '\'' +
                ", text='" + text + '\'' +
                '}';
    }

    @SerializedName("id")
    private int id;

    @SerializedName("likes")
    private int likes;

    @SerializedName("meaning")
    private String meaning;

    @SerializedName("naughty")
    private Boolean naughty;

    @SerializedName("pronunciation")
    private String pronunciation;

    @SerializedName("text")
    private String text;





    // Constructors, getters, and setters
    public Word(int id, int likes, String meaning, String pronunciation, String text, Boolean naughty) {
        this.id = id;
        this.meaning = meaning;
        this.pronunciation = pronunciation;
        this.text = text;
        this.likes = likes;
        this.naughty = naughty;
    }

    public int getId() {
        return id;
    }


    public String getMeaning() {
        return meaning;
    }


    public String getPronunciation() {
        return pronunciation;
    }

        public String getText() {
        return text;
    }

    public void setId(int id) {
        this.id = id;
    }


    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }


    public void setPronunciation(String pronunciation) {
        this.pronunciation = pronunciation;
    }

    public void setText(String text) {
        this.text = text;
    }


    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public boolean getNaughty() {
        return naughty;
    }

    public void setNaughty(Boolean naughty) {
        this.naughty = naughty;
    }
}
