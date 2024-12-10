package com.bsuir.justfordrawer;

public class Award {
    private String awardName;
    private boolean win;
    private String nominationName;
    private int awardYear;

    public Award(){
        //Empty constructor
    }
    public Award(String awardName, boolean win, String nominationName, int awardYear) {
        this.awardName = awardName;
        this.win = win;
        this.nominationName = nominationName;
        this.awardYear = awardYear;
    }

    public String getAwardName() {
        return awardName;
    }

    public boolean isWin() {
        return win;
    }

    public String getNominationName() {
        return nominationName;
    }

    public int getAwardYear() {
        return awardYear;
    }
}
