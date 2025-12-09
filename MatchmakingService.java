import java.util.*;

/**
 * Core matchmaking service that manages queues and forms matches.
 * Uses PriorityQueues for each game mode and implements tick-based matchmaking.
 */
public class MatchmakingService {
    private PlayerDatabase playerDatabase;
    private Map<GameMode, PriorityQueue<QueueTicket>> allQueues;
    private List<Match> activeMatches;
    private int matchCounter; // For generating unique match IDs
    private int ticketCounter; // For generating unique ticket IDs
    private static final long TICK_DURATION = 5000; // 5 seconds per tick
    private static final int BASE_TOLERANCE = 50; // Base MMR tolerance
    
    /**
     * Constructor initializes the service with empty queues.
     * @param playerDatabase The player database to use
     */
    public MatchmakingService(PlayerDatabase playerDatabase) {
        this.playerDatabase = playerDatabase;
        this.allQueues = new HashMap<>();
        this.activeMatches = new ArrayList<>();
        this.matchCounter = 0;
        this.ticketCounter = 0;
        
        // Initialize queues for each game mode
        for (GameMode mode : GameMode.values()) {
            allQueues.put(mode, new PriorityQueue<>());
        }
    }
    
    /**
     * Queues a party for matchmaking in a specific game mode.
     * @param party The party to queue
     * @param mode The game mode to queue for
     * @return true if successfully queued, false if validation failed
     */
    public boolean queueParty(Party party, GameMode mode) {
        // Validation: Check if party size is valid for the mode
        if (!party.canQueueFor(mode)) {
            return false; // Party too large for this mode
        }
        
        // Validation: Check if all players are available
        for (Player player : party.getMembers()) {
            if (player.getStatus() == PlayerStatus.IN_GAME) {
                return false; // Player already in a game
            }
            if (player.isBanned()) {
                return false; // Player is banned
            }
        }
        
        // Create ticket and add to appropriate queue
        String ticketID = "TICKET_" + (ticketCounter++);
        QueueTicket ticket = new QueueTicket(party, mode.name(), ticketID);
        party.setSelectedMode(mode);
        party.setQueueStartTime(System.currentTimeMillis());
        
        // Set all players to IN_QUEUE status
        for (Player player : party.getMembers()) {
            player.setStatus(PlayerStatus.IN_QUEUE);
            player.setQueueStartTime(System.currentTimeMillis());
        }
        
        allQueues.get(mode).offer(ticket);
        return true;
    }
    
    /**
     * Main tick method that processes queues and creates matches.
     * This is called periodically (e.g., every 5 seconds).
     */
    public void createMatches() {
        long currentTime = System.currentTimeMillis();
        
        // Process each game mode queue
        for (GameMode mode : GameMode.values()) {
            PriorityQueue<QueueTicket> queue = allQueues.get(mode);
            if (queue.isEmpty()) {
                continue;
            }
            
            // Update priority scores for all tickets in queue
            updateQueuePriorities(queue);
            
            // Process matches for this mode
            processModeQueue(mode, queue, currentTime);
        }
    }
    
    /**
     * Updates priority scores for all tickets in a queue.
     * @param queue The queue to update
     */
    private void updateQueuePriorities(PriorityQueue<QueueTicket> queue) {
        // Rebuild the queue to reflect updated priorities
        List<QueueTicket> tickets = new ArrayList<>();
        while (!queue.isEmpty()) {
            QueueTicket ticket = queue.poll();
            ticket.updatePriorityScore();
            tickets.add(ticket);
        }
        for (QueueTicket ticket : tickets) {
            queue.offer(ticket);
        }
    }
    
    /**
     * Processes a single game mode queue to form matches.
     * @param mode The game mode being processed
     * @param queue The queue for this mode
     * @param currentTime Current system time
     */
    private void processModeQueue(GameMode mode, PriorityQueue<QueueTicket> queue, long currentTime) {
        int totalPlayersNeeded = mode.getTotalPlayers();
        
        // Keep trying to form matches while we have enough players
        while (true) {
            // Collect enough parties to potentially form a match
            List<QueueTicket> candidates = new ArrayList<>();
            int totalPlayers = 0;
            
            // Poll parties until we have enough players for at least one match
            while (!queue.isEmpty() && totalPlayers < totalPlayersNeeded) {
                QueueTicket ticket = queue.poll();
                candidates.add(ticket);
                totalPlayers += ticket.getParty().getSize();
            }
            
            // If we don't have enough players, put them all back and exit
            if (totalPlayers < totalPlayersNeeded) {
                for (QueueTicket ticket : candidates) {
                    queue.offer(ticket);
                }
                return;
            }
            
            // Try to form a match from candidates
            MatchResult result = tryFormMatch(mode, candidates, currentTime);
            
            if (result.match != null) {
                // Match formed successfully
                finalizeMatch(result.match, result.usedTickets);
                activeMatches.add(result.match);
                
                // Put unused tickets back in queue
                for (QueueTicket ticket : result.unusedTickets) {
                    queue.offer(ticket);
                }
            } else {
                // Couldn't form match, put all tickets back
                for (QueueTicket ticket : candidates) {
                    ticket.getParty().setQueueStartTime(currentTime); // Update wait time for priority
                    queue.offer(ticket);
                }
                return; // Exit to avoid infinite loop
            }
        }
    }
    
    /**
     * Helper class to return match formation results.
     */
    private static class MatchResult {
        Match match;
        List<QueueTicket> usedTickets;
        List<QueueTicket> unusedTickets;
        
        MatchResult(Match match, List<QueueTicket> usedTickets, List<QueueTicket> unusedTickets) {
            this.match = match;
            this.usedTickets = usedTickets;
            this.unusedTickets = unusedTickets;
        }
    }
    
    /**
     * Attempts to form a match from the given candidates.
     * Uses greedy algorithm: fill teams from largest parties first.
     * @param mode The game mode
     * @param candidates List of candidate tickets
     * @param currentTime Current system time
     * @return MatchResult containing match and ticket usage information
     */
    private MatchResult tryFormMatch(GameMode mode, List<QueueTicket> candidates, long currentTime) {
        int teamSize = mode.getTeamSize();
        List<Player> teamA = new ArrayList<>();
        List<Player> teamB = new ArrayList<>();
        List<QueueTicket> usedTickets = new ArrayList<>();
        List<QueueTicket> unusedTickets = new ArrayList<>();
        
        // Sort candidates by party size (largest first) for greedy team formation
        List<QueueTicket> sortedCandidates = new ArrayList<>(candidates);
        sortedCandidates.sort((a, b) -> Integer.compare(b.getParty().getSize(), a.getParty().getSize()));
        
        // Greedily fill teams
        boolean fillTeamA = true;
        for (QueueTicket ticket : sortedCandidates) {
            Party party = ticket.getParty();
            List<Player> partyMembers = party.getMembers();
            
            if (fillTeamA) {
                if (teamA.size() + partyMembers.size() <= teamSize) {
                    teamA.addAll(partyMembers);
                    usedTickets.add(ticket);
                    if (teamA.size() == teamSize) {
                        fillTeamA = false;
                    }
                } else {
                    // Party too large for remaining teamA space, skip for now
                    unusedTickets.add(ticket);
                }
            } else {
                if (teamB.size() + partyMembers.size() <= teamSize) {
                    teamB.addAll(partyMembers);
                    usedTickets.add(ticket);
                    if (teamB.size() == teamSize) {
                        break; // Both teams full
                    }
                } else {
                    // Party too large for remaining teamB space, skip
                    unusedTickets.add(ticket);
                }
            }
        }
        
        // Check if we have full teams
        if (teamA.size() != teamSize || teamB.size() != teamSize) {
            // Couldn't form full teams, mark all as unused
            unusedTickets.addAll(usedTickets);
            usedTickets.clear();
            return new MatchResult(null, usedTickets, unusedTickets);
        }
        
        // Check if match is balanced using dynamic tolerance
        // Use the longest-waiting ticket's tolerance
        int maxTolerance = BASE_TOLERANCE;
        for (QueueTicket ticket : usedTickets) {
            int tolerance = ticket.getDynamicTolerance(currentTime, TICK_DURATION);
            if (tolerance > maxTolerance) {
                maxTolerance = tolerance;
            }
        }
        
        // Calculate current MMRs
        double teamAMMR = calculateAverageMMR(teamA);
        double teamBMMR = calculateAverageMMR(teamB);
        double mmrDifference = Math.abs(teamAMMR - teamBMMR);
        
        // Try to rebalance by swapping players if needed
        if (mmrDifference > maxTolerance) {
            if (!tryRebalanceTeams(teamA, teamB, maxTolerance)) {
                // Match is too unbalanced, return all tickets as unused
                unusedTickets.addAll(usedTickets);
                usedTickets.clear();
                return new MatchResult(null, usedTickets, unusedTickets);
            }
        }
        
        // Create match with (potentially rebalanced) teams
        String matchID = "MATCH_" + (matchCounter++);
        Match match = new Match(matchID, mode, teamA, teamB);
        
        return new MatchResult(match, usedTickets, unusedTickets);
    }
    
    /**
     * Attempts to rebalance teams by swapping players between them.
     * @param teamA First team (modified in place)
     * @param teamB Second team (modified in place)
     * @param tolerance The MMR tolerance
     * @return true if rebalancing was successful, false otherwise
     */
    private boolean tryRebalanceTeams(List<Player> teamA, List<Player> teamB, int tolerance) {
        // Try swapping individual players to improve balance
        for (int i = 0; i < teamA.size(); i++) {
            for (int j = 0; j < teamB.size(); j++) {
                // Swap players
                Player temp = teamA.get(i);
                teamA.set(i, teamB.get(j));
                teamB.set(j, temp);
                
                // Recalculate MMRs
                double newTeamAMMR = calculateAverageMMR(teamA);
                double newTeamBMMR = calculateAverageMMR(teamB);
                
                if (Math.abs(newTeamAMMR - newTeamBMMR) <= tolerance) {
                    // Rebalancing successful
                    return true;
                }
                
                // Swap back
                temp = teamA.get(i);
                teamA.set(i, teamB.get(j));
                teamB.set(j, temp);
            }
        }
        
        return false; // Couldn't rebalance
    }
    
    /**
     * Calculates average MMR for a list of players.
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
     * Finalizes a match by updating player statuses.
     * @param match The match to finalize
     * @param usedTickets The tickets that were used to form this match
     */
    private void finalizeMatch(Match match, List<QueueTicket> usedTickets) {
        // Update all players in the match
        for (Player player : match.getTeamA()) {
            player.setStatus(PlayerStatus.IN_GAME);
            player.setCurrentMatchID(match.getMatchID());
        }
        for (Player player : match.getTeamB()) {
            player.setStatus(PlayerStatus.IN_GAME);
            player.setCurrentMatchID(match.getMatchID());
        }
    }
    
    /**
     * Gets the size of a specific queue.
     * @param mode The game mode
     * @return The number of tickets in the queue
     */
    public int getQueueSize(GameMode mode) {
        return allQueues.get(mode).size();
    }
    
    /**
     * Gets all active matches.
     * @return List of active matches
     */
    public List<Match> getActiveMatches() {
        return new ArrayList<>(activeMatches);
    }
    
    /**
     * Gets the player database.
     * @return The player database
     */
    public PlayerDatabase getPlayerDatabase() {
        return playerDatabase;
    }
}

