import java.util.ArrayList;
import java.util.List;

/**
 * Represents a party of players queueing together.
 * A party can contain 1 or more players and manages their collective matchmaking data.
 */
public class Party {
    private String partyID;
    private List<Player> members;
    private Player leader;
    private int size;
    private double averageMMR;
    private String partyStatus; // QUEUEING, IN_MATCH
    private long queueStartTime;
    private GameMode selectedMode;
    
    /**
     * Constructor for creating a new Party.
     * @param partyID Unique identifier for the party
     * @param leader The leader of the party
     */
    public Party(String partyID, Player leader) {
        this.partyID = partyID;
        this.members = new ArrayList<>();
        this.leader = leader;
        this.members.add(leader);
        this.size = 1;
        this.partyStatus = "QUEUEING";
        this.queueStartTime = 0;
        this.selectedMode = null;
        calculateAverageMMR();
    }
    
    /**
     * Adds a player to the party.
     * Validates MMR restrictions: 15% difference between member and leader for competitive modes.
     * @param player The player to add
     * @param isCompetitive Whether this is a competitive mode (enforces MMR restrictions)
     * @return true if player was added successfully, false if validation failed
     */
    public boolean addMember(Player player, boolean isCompetitive) {
        if (isCompetitive) {
            // Check if player's MMR is within 15% of leader's MMR
            double leaderMMR = leader.getMmr();
            double playerMMR = player.getMmr();
            double maxDifference = leaderMMR * 0.15;
            
            if (Math.abs(playerMMR - leaderMMR) > maxDifference) {
                return false; // MMR difference too large
            }
        }
        
        members.add(player);
        size = members.size();
        player.setInParty(true);
        player.setPartyID(partyID);
        calculateAverageMMR();
        return true;
    }
    
    /**
     * Removes a player from the party.
     * @param player The player to remove
     * @return true if player was removed, false if not found
     */
    public boolean removeMember(Player player) {
        boolean removed = members.remove(player);
        if (removed) {
            size = members.size();
            player.setInParty(false);
            player.setPartyID(null);
            if (size > 0 && leader.equals(player)) {
                // If leader left, assign new leader
                leader = members.get(0);
            }
            calculateAverageMMR();
        }
        return removed;
    }
    
    /**
     * Calculates the average MMR of all party members.
     */
    private void calculateAverageMMR() {
        if (members.isEmpty()) {
            averageMMR = 0;
            return;
        }
        
        int totalMMR = 0;
        for (Player player : members) {
            totalMMR += player.getMmr();
        }
        averageMMR = (double) totalMMR / members.size();
    }
    
    /**
     * Gets the average MMR of the party.
     * @return The average MMR
     */
    public double getAverageMMR() {
        return averageMMR;
    }
    
    /**
     * Gets all members of the party.
     * @return A copy of the members list
     */
    public List<Player> getMembers() {
        return new ArrayList<>(members);
    }
    
    /**
     * Checks if the party can queue for a specific game mode.
     * @param mode The game mode to check
     * @return true if party size is valid for the mode
     */
    public boolean canQueueFor(GameMode mode) {
        return size <= mode.getTeamSize();
    }
    
    // Getters and Setters
    public String getPartyID() {
        return partyID;
    }
    
    public Player getLeader() {
        return leader;
    }
    
    public int getSize() {
        return size;
    }
    
    public String getPartyStatus() {
        return partyStatus;
    }
    
    public void setPartyStatus(String partyStatus) {
        this.partyStatus = partyStatus;
    }
    
    public long getQueueStartTime() {
        return queueStartTime;
    }
    
    public void setQueueStartTime(long queueStartTime) {
        this.queueStartTime = queueStartTime;
    }
    
    public GameMode getSelectedMode() {
        return selectedMode;
    }
    
    public void setSelectedMode(GameMode selectedMode) {
        this.selectedMode = selectedMode;
    }
    
    @Override
    public String toString() {
        return "Party{" +
                "partyID='" + partyID + '\'' +
                ", size=" + size +
                ", averageMMR=" + String.format("%.2f", averageMMR) +
                ", status='" + partyStatus + '\'' +
                '}';
    }
}

