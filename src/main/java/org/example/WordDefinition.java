package org.example;

import jakarta.persistence.*;

@Entity
public class WordDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String wordType;

    @Column(columnDefinition = "TEXT")
    private String definition;

    @Column(columnDefinition = "TEXT")
    private String example;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id")
    private Word word;

    private String vnDefinition;
    private String vnExample;


    // getter & setter
    public void setWord(Word word) { this.word = word; }
    public void setWordType(String wordType) { this.wordType = wordType; }
    public void setDefinition(String definition) { this.definition = definition; }
    public void setExample(String example) { this.example = example; }
    public void setVnDefinition(String vnDefinition) { this.vnDefinition = vnDefinition; }
    public void setVnExample(String vnExample) { this.vnExample = vnExample; }
}
