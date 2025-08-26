package org.example;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String word;
    private String imageUrl;
    private String phoneticUk;
    private String phoneticUs;
    private String audioUkPath;
    private String audioUsPath;


    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WordDefinition> definitions = new ArrayList<>();

    // getter & setter
    public Long getId() { return id; }
    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getPhoneticUk() { return phoneticUk; }
    public void setPhoneticUk(String phoneticUk) { this.phoneticUk = phoneticUk; }
    public String getPhoneticUs() { return phoneticUs; }
    public void setPhoneticUs(String phoneticUs) { this.phoneticUs = phoneticUs; }
    public String getAudioUkPath() { return audioUkPath; }
    public void setAudioUkPath(String audioUkPath) { this.audioUkPath = audioUkPath; }
    public String getAudioUsPath() { return audioUsPath; }
    public void setAudioUsPath(String audioUsPath) { this.audioUsPath = audioUsPath; }
    public List<WordDefinition> getDefinitions() { return definitions; }
}
