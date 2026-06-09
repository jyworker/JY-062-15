package com.ddz.server;

public class GameConfig {

    private String mode;
    private String modeName;
    private int numPlayers;
    private int landlordCardCount;
    private int cardsPerPlayer;
    private int baseBid;
    private int maxBid;
    private int bombMultiplier;
    private int springMultiplier;
    private boolean shuffleDeck;
    private boolean laiziEnabled;
    private int laiziCardCount;

    public GameConfig() {
        this.mode = "classic";
        this.modeName = "经典模式";
        this.numPlayers = 3;
        this.landlordCardCount = 3;
        this.cardsPerPlayer = 17;
        this.baseBid = 1;
        this.maxBid = 3;
        this.bombMultiplier = 2;
        this.springMultiplier = 2;
        this.shuffleDeck = true;
        this.laiziEnabled = false;
        this.laiziCardCount = 1;
    }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getModeName() { return modeName; }
    public void setModeName(String modeName) { this.modeName = modeName; }

    public int getNumPlayers() { return numPlayers; }
    public void setNumPlayers(int numPlayers) { this.numPlayers = numPlayers; }

    public int getLandlordCardCount() { return landlordCardCount; }
    public void setLandlordCardCount(int landlordCardCount) { this.landlordCardCount = landlordCardCount; }

    public int getCardsPerPlayer() { return cardsPerPlayer; }
    public void setCardsPerPlayer(int cardsPerPlayer) { this.cardsPerPlayer = cardsPerPlayer; }

    public int getBaseBid() { return baseBid; }
    public void setBaseBid(int baseBid) { this.baseBid = baseBid; }

    public int getMaxBid() { return maxBid; }
    public void setMaxBid(int maxBid) { this.maxBid = maxBid; }

    public int getBombMultiplier() { return bombMultiplier; }
    public void setBombMultiplier(int bombMultiplier) { this.bombMultiplier = bombMultiplier; }

    public int getSpringMultiplier() { return springMultiplier; }
    public void setSpringMultiplier(int springMultiplier) { this.springMultiplier = springMultiplier; }

    public boolean isShuffleDeck() { return shuffleDeck; }
    public void setShuffleDeck(boolean shuffleDeck) { this.shuffleDeck = shuffleDeck; }

    public boolean isLaiziEnabled() { return laiziEnabled; }
    public void setLaiziEnabled(boolean laiziEnabled) { this.laiziEnabled = laiziEnabled; }

    public int getLaiziCardCount() { return laiziCardCount; }
    public void setLaiziCardCount(int laiziCardCount) { this.laiziCardCount = laiziCardCount; }

    @Override
    public String toString() {
        return "GameConfig{" +
                "mode='" + mode + '\'' +
                ", modeName='" + modeName + '\'' +
                ", numPlayers=" + numPlayers +
                ", landlordCardCount=" + landlordCardCount +
                ", cardsPerPlayer=" + cardsPerPlayer +
                ", baseBid=" + baseBid +
                ", maxBid=" + maxBid +
                ", bombMultiplier=" + bombMultiplier +
                ", springMultiplier=" + springMultiplier +
                ", shuffleDeck=" + shuffleDeck +
                ", laiziEnabled=" + laiziEnabled +
                ", laiziCardCount=" + laiziCardCount +
                '}';
    }
}
