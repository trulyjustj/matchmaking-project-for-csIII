/**
 * Represents a queue ticket that is placed in the PriorityQueue.
 * Implements Comparable to define priority based on wait time (primary) and MMR (secondary).
 * 
 * Priority System (Plan A - Wait Time):
 * - Primary factor: Wait Time (earliest queueStartTime = highest priority)
 * - Secondary factor: Skill (closest to ideal MMR as tie-breaker)
 * - Dynamic tolerance: MMR tolerance expands as wait time increases
 */
public class QueueTicket implements Comparable<QueueTicket> {
    private Party party;
    private long queueStartTime;
    private String mode;
    private int avgMMR; // Cached from party for easier comparisons
    private int priorityScore;
    private String ticketID;
    private static final int IDEAL_MMR = 1500; // Server's ideal MMR
    
    /**
     * Constructor for creating a new QueueTicket.
     * @param party The party this ticket represents
     * @param mode The game mode they're queueing for
     * @param ticketID Unique identifier for this ticket
     */
    public QueueTicket(Party party, String mode, String ticketID) {
        this.party = party;
        this.mode = mode;
        this.ticketID = ticketID;
        this.queueStartTime = System.currentTimeMillis();
        this.avgMMR = (int) party.getAverageMMR();
        this.priorityScore = calculatePriorityScore();
    }
    
    /**
     * Calculates the priority score based on wait time and MMR.
     * Lower score = higher priority (for min-heap behavior).
     * @return The priority score
     */
    private int calculatePriorityScore() {
        // Primary: Wait time (earlier = higher priority)
        // We'll use negative wait time so earlier times have lower (higher priority) scores
        long waitTime = System.currentTimeMillis() - queueStartTime;
        
        // Secondary: Distance from ideal MMR (closer = higher priority)
        int mmrDistance = Math.abs(avgMMR - IDEAL_MMR);
        
        // Combine: wait time is primary, MMR distance is secondary (much smaller weight)
        // Using wait time in milliseconds, MMR distance scaled down
        return (int) (-waitTime / 1000) + (mmrDistance / 100); // Wait time dominates
    }
    
    /**
     * Updates the priority score based on current time.
     * Should be called periodically to reflect increasing wait time.
     */
    public void updatePriorityScore() {
        this.priorityScore = calculatePriorityScore();
    }
    
    /**
     * Compares this ticket to another based on priority.
     * @param other The other ticket to compare
     * @return Negative if this has higher priority, positive if lower, 0 if equal
     */
    @Override
    public int compareTo(QueueTicket other) {
        // Primary: Compare by wait time (earlier = higher priority)
        long thisWaitTime = System.currentTimeMillis() - this.queueStartTime;
        long otherWaitTime = System.currentTimeMillis() - other.queueStartTime;
        
        int waitTimeComparison = Long.compare(thisWaitTime, otherWaitTime);
        if (waitTimeComparison != 0) {
            // If wait times are different, prioritize longer wait time (higher priority)
            return -waitTimeComparison; // Negate to make longer wait = higher priority
        }
        
        // Secondary: If wait times are equal, prioritize closer to ideal MMR
        int thisDistance = Math.abs(this.avgMMR - IDEAL_MMR);
        int otherDistance = Math.abs(other.avgMMR - IDEAL_MMR);
        return Integer.compare(thisDistance, otherDistance);
    }
    
    /**
     * Calculates the dynamic MMR tolerance for this ticket.
     * Base tolerance is 50 MMR, increases by 5 MMR per tick waited.
     * @param currentTime Current system time in milliseconds
     * @param tickDuration Duration of one tick in milliseconds
     * @return The MMR tolerance for this ticket
     */
    public int getDynamicTolerance(long currentTime, long tickDuration) {
        long waitTime = currentTime - queueStartTime;
        int ticksWaited = (int) (waitTime / tickDuration);
        int baseTolerance = 50;
        int toleranceIncrease = ticksWaited * 5;
        return baseTolerance + toleranceIncrease;
    }
    
    // Getters and Setters
    public Party getParty() {
        return party;
    }
    
    public long getQueueStartTime() {
        return queueStartTime;
    }
    
    public String getMode() {
        return mode;
    }
    
    public int getAvgMMR() {
        return avgMMR;
    }
    
    public String getTicketID() {
        return ticketID;
    }
    
    public int getPriorityScore() {
        return priorityScore;
    }
    
    @Override
    public String toString() {
        return "QueueTicket{" +
                "ticketID='" + ticketID + '\'' +
                ", mode='" + mode + '\'' +
                ", avgMMR=" + avgMMR +
                ", waitTime=" + (System.currentTimeMillis() - queueStartTime) + "ms" +
                '}';
    }
}

