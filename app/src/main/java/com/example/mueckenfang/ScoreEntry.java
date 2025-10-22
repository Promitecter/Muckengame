package com.example.mueckenfang;

public class ScoreEntry {
    public final String name;
    public final int score;
    public final long ts;
    public ScoreEntry(String name, int score, long ts) {
        this.name = name;
        this.score = score;
        this.ts = ts;
    }
}
