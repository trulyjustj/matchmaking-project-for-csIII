/**
 * Represents a player in the matchmaking system.
 * Stores all player information including MMR, status, and matchmaking-related data.
 */
public class Player {
    // Basic Information
    private String username;
    private int mmr;  // Matchmaking Rating (0-3000)
    private String playerID;
    private PlayerStatus status;
    
    // Rank based on MMR
    private String rank;
    
    // Matchmaking / Game-related
    private long queueStartTime;
    private String currentMatchID;
    private GameMode preferredMode;
    private Region region;
    
    // Player State
    private boolean isBanned;
    private boolean isInParty;
    private String partyID;
    private int connectionQuality; // ping or stability rating
    
    // Performance / History
    private int wins;
    private int losses;
    private int gamesPlayed;
    private int recentMMRChange;
    
    /**
     * Constructor for creating a new Player.
     * @param username Unique username for the player
     * @param mmr Initial Matchmaking Rating (0-3000)
     * @param playerID Unique identifier for the player
     * @param region Player's preferred region
     */
    public Player(String username, int mmr, String playerID, Region region) {
        this.username = username;
        this.mmr = mmr;
        this.playerID = playerID;
        this.region = region;
        this.status = PlayerStatus.OFFLINE;
        this.rank = calculateRank(mmr);
        this.queueStartTime = 0;
        this.currentMatchID = null;
        this.isBanned = false;
        this.isInParty = false;
        this.partyID = null;
        this.connectionQuality = 0;
        this.wins = 0;
        this.losses = 0;
        this.gamesPlayed = 0;
        this.recentMMRChange = 0;
    }
    
    /**
     * Calculates rank based on MMR.
     * @param mmr The player's MMR
     * @return Rank string (Bronze, Silver, Gold, Platinum, Diamond, Master, Grandmaster)
     */
    private String calculateRank(int mmr) {
        if (mmr < 500) return "Bronze";
        if (mmr < 1000) return "Silver";
        if (mmr < 1500) return "Gold";
        if (mmr < 2000) return "Platinum";
        if (mmr < 2500) return "Diamond";
        if (mmr < 2800) return "Master";
        return "Grandmaster";
    }
    
    // Getters and Setters
    public String getUsername() {
        return username;
    }
    
    public int getMmr() {
        return mmr;
    }
    
    public void setMmr(int mmr) {
        this.mmr = mmr;
        this.rank = calculateRank(mmr);
    }
    
    public String getPlayerID() {
        return playerID;
    }
    
    public PlayerStatus getStatus() {
        return status;
    }
    
    public void setStatus(PlayerStatus status) {
        this.status = status;
    }
    
    public String getRank() {
        return rank;
    }
    
    public long getQueueStartTime() {
        return queueStartTime;
    }
    
    public void setQueueStartTime(long queueStartTime) {
        this.queueStartTime = queueStartTime;
    }
    
    public String getCurrentMatchID() {
        return currentMatchID;
    }
    
    public void setCurrentMatchID(String currentMatchID) {
        this.currentMatchID = currentMatchID;
    }
    
    public GameMode getPreferredMode() {
        return preferredMode;
    }
    
    public void setPreferredMode(GameMode preferredMode) {
        this.preferredMode = preferredMode;
    }
    
    public Region getRegion() {
        return region;
    }
    
    public void setRegion(Region region) {
        this.region = region;
    }
    
    public boolean isBanned() {
        return isBanned;
    }
    
    public void setBanned(boolean banned) {
        isBanned = banned;
    }
    
    public boolean isInParty() {
        return isInParty;
    }
    
    public void setInParty(boolean inParty) {
        isInParty = inParty;
    }
    
    public String getPartyID() {
        return partyID;
    }
    
    public void setPartyID(String partyID) {
        this.partyID = partyID;
    }
    
    public int getConnectionQuality() {
        return connectionQuality;
    }
    
    public void setConnectionQuality(int connectionQuality) {
        this.connectionQuality = connectionQuality;
    }
    
    public int getWins() {
        return wins;
    }
    
    public void setWins(int wins) {
        this.wins = wins;
    }
    
    public int getLosses() {
        return losses;
    }
    
    public void setLosses(int losses) {
        this.losses = losses;
    }
    
    public int getGamesPlayed() {
        return gamesPlayed;
    }
    
    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }
    
    public int getRecentMMRChange() {
        return recentMMRChange;
    }
    
    public void setRecentMMRChange(int recentMMRChange) {
        this.recentMMRChange = recentMMRChange;
    }
    
    @Override
    public String toString() {
        return "Player{" +
                "username='" + username + '\'' +
                ", mmr=" + mmr +
                ", status=" + status +
                ", rank='" + rank + '\'' +
                '}';
    }
}

