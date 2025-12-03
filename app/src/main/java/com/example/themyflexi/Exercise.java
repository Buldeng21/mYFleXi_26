package com.example.themyflexi;

import java.io.Serializable;

public class Exercise implements Serializable {
    private long id;
    private String name;
    private int sets;
    private int reps;


    public Exercise(String name, int sets, int reps) {
        this.name = name;
        this.sets = sets;
        this.reps = reps;
    }

    public Exercise(long id, String name, int sets, int reps) {
        this.id = id;
        this.name = name;
        this.sets = sets;
        this.reps = reps;
    }


    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public void setName(String name) {
        this.name = name;
    }
}