/**
 * Enum representing the current status of a player in the matchmaking system.
 */
public enum PlayerStatus {
    ONLINE,      // Player is online but not in queue
    OFFLINE,     // Player is offline
    IN_QUEUE,    // Player is currently in a matchmaking queue
    IN_GAME      // Player is currently in a match
}

