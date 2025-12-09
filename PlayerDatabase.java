import java.util.HashMap;
import java.util.Map;

/**
 * Database for storing and retrieving Player objects.
 * Uses HashMap for O(1) average time lookup by username.
 * Ensures usernames are unique by checking the map before insertion.
 */
public class PlayerDatabase {
    private Map<String, Player> players; // Key: username, Value: Player object
    
    /**
     * Constructor initializes an empty HashMap.
     */
    public PlayerDatabase() {
        this.players = new HashMap<>();
    }
    
    /**
     * Registers a new player in the database.
     * @param player The player to register
     * @return true if registration was successful, false if username already exists
     */
    public boolean registerPlayer(Player player) {
        if (players.containsKey(player.getUsername())) {
            return false; // Username already exists
        }
        players.put(player.getUsername(), player);
        return true;
    }
    
    /**
     * Retrieves a player by username.
     * @param username The username to look up
     * @return The Player object if found, null otherwise
     */
    public Player getPlayer(String username) {
        return players.get(username);
    }
    
    /**
     * Checks if a player exists in the database.
     * @param username The username to check
     * @return true if player exists, false otherwise
     */
    public boolean playerExists(String username) {
        return players.containsKey(username);
    }
    
    /**
     * Gets the total number of players in the database.
     * @return The size of the database
     */
    public int size() {
        return players.size();
    }
    
    /**
     * Removes a player from the database.
     * @param username The username of the player to remove
     * @return The removed Player object, or null if not found
     */
    public Player removePlayer(String username) {
        return players.remove(username);
    }
}

