/**
 * Enum representing different game modes supported by the matchmaking service.
 */
public enum GameMode {
    ONE_VS_ONE(1, 1),   // 1v1 mode
    THREE_VS_THREE(3, 3), // 3v3 mode
    FIVE_VS_FIVE(5, 5);   // 5v5 mode
    
    private final int teamSize;
    private final int totalPlayers;
    
    GameMode(int teamSize, int totalPlayers) {
        this.teamSize = teamSize;
        this.totalPlayers = totalPlayers;
    }
    
    public int getTeamSize() {
        return teamSize;
    }
    
    public int getTotalPlayers() {
        return totalPlayers;
    }
}

