import java.util.ArrayList;
import java.util.List;

/**
 * Represents a match that has been formed between two teams.
 */
public class Match {
    private String matchID;
    private GameMode mode;
    private List<Player> teamA;
    private List<Player> teamB;
    private double teamAMMR;
    private double teamBMMR;
    private long matchStartTime;
    
    /**
     * Constructor for creating a new Match.
     * @param matchID Unique identifier for the match
     * @param mode The game mode
     * @param teamA First team
     * @param teamB Second team
     */
    public Match(String matchID, GameMode mode, List<Player> teamA, List<Player> teamB) {
        this.matchID = matchID;
        this.mode = mode;
        this.teamA = new ArrayList<>(teamA);
        this.teamB = new ArrayList<>(teamB);
        this.matchStartTime = System.currentTimeMillis();
        calculateTeamMMRs();
    }
    
    /**
     * Calculates the average MMR for both teams.
     */
    private void calculateTeamMMRs() {
        teamAMMR = calculateAverageMMR(teamA);
        teamBMMR = calculateAverageMMR(teamB);
    }
    
    /**
     * Calculates average MMR for a list of players.
     * @param players The list of players
     * @return The average MMR
     */
    private double calculateAverageMMR(List<Player> players) {
        if (players.isEmpty()) return 0;
        int total = 0;
        for (Player player : players) {
            total += player.getMmr();
        }
        return (double) total / players.size();
    }
    
    /**
     * Checks if the match is balanced based on MMR difference.
     * @param tolerance The maximum allowed MMR difference
     * @return true if match is balanced, false otherwise
     */
    public boolean isBalanced(int tolerance) {
        return Math.abs(teamAMMR - teamBMMR) <= tolerance;
    }
    
    /**
     * Gets the MMR difference between teams.
     * @return The absolute difference in average MMR
     */
    public double getMMRDifference() {
        return Math.abs(teamAMMR - teamBMMR);
    }
    
    // Getters
    public String getMatchID() {
        return matchID;
    }
    
    public GameMode getMode() {
        return mode;
    }
    
    public List<Player> getTeamA() {
        return teamA;
    }
    
    public List<Player> getTeamB() {
        return teamB;
    }
    
    public double getTeamAMMR() {
        return teamAMMR;
    }
    
    public double getTeamBMMR() {
        return teamBMMR;
    }
    
    public long getMatchStartTime() {
        return matchStartTime;
    }
    
    @Override
    public String toString() {
        return "Match{" +
                "matchID='" + matchID + '\'' +
                ", mode=" + mode +
                ", teamA_size=" + teamA.size() +
                ", teamB_size=" + teamB.size() +
                ", teamA_MMR=" + String.format("%.2f", teamAMMR) +
                ", teamB_MMR=" + String.format("%.2f", teamBMMR) +
                ", MMR_diff=" + String.format("%.2f", getMMRDifference()) +
                '}';
    }
}

