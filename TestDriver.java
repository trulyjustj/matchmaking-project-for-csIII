/**
 * Comprehensive test driver for the Matchmaking Service.
 * Tests all required scenarios as specified in the project requirements.
 */
public class TestDriver {
    private PlayerDatabase playerDatabase;
    private MatchmakingService matchmakingService;
    private int testNumber = 1;
    
    public static void main(String[] args) {
        TestDriver driver = new TestDriver();
        driver.runAllTests();
    }
    
    public TestDriver() {
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
    }
    
    /**
     * Runs all test scenarios.
     */
    public void runAllTests() {
        System.out.println("==========================================");
        System.out.println("MATCHMAKING SERVICE TEST SUITE");
        System.out.println("==========================================\n");
        
        testComponentTests();
        testServiceLogicTests();
        
        System.out.println("\n==========================================");
        System.out.println("ALL TESTS COMPLETED");
        System.out.println("==========================================");
    }
    
    /**
     * Component Tests (Unit Tests)
     */
    private void testComponentTests() {
        System.out.println("--- COMPONENT TESTS (Unit Tests) ---\n");
        
        testPlayerDatabase();
        testPartyAverageMMR();
        testQueueTicketPriority();
        
        System.out.println();
    }
    
    /**
     * Test 1: PlayerDatabase - registerPlayer and getPlayer
     */
    private void testPlayerDatabase() {
        printTestHeader("PlayerDatabase: registerPlayer and getPlayer");
        
        // Test successful registration
        Player player1 = new Player("testPlayer1", 1500, "P1", Region.NA);
        boolean registered = playerDatabase.registerPlayer(player1);
        System.out.println("Register player1: " + (registered ? "PASS" : "FAIL"));
        
        // Test retrieval
        Player retrieved = playerDatabase.getPlayer("testPlayer1");
        System.out.println("Retrieve player1: " + (retrieved != null && retrieved.getUsername().equals(player1.getUsername()) ? "PASS" : "FAIL"));
        
        // Test duplicate registration
        Player duplicate = new Player("testPlayer1", 1600, "P2", Region.EU);
        boolean duplicateRegistered = playerDatabase.registerPlayer(duplicate);
        System.out.println("Duplicate registration rejected: " + (!duplicateRegistered ? "PASS" : "FAIL"));
        
        // Test getPlayer for non-existent player
        Player notFound = playerDatabase.getPlayer("nonExistent");
        System.out.println("Non-existent player returns null: " + (notFound == null ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 2: Party - getAverageMmr() logic
     */
    private void testPartyAverageMMR() {
        printTestHeader("Party: getAverageMmr() calculation");
        
        // Test: Party of [1000, 1100] -> avg 1050
        Player p1 = new Player("p1", 1000, "P1", Region.NA);
        Player p2 = new Player("p2", 1100, "P2", Region.NA);
        Party party1 = new Party("PARTY1", p1);
        party1.addMember(p2, false);
        double avg1 = party1.getAverageMMR();
        System.out.println("Party [1000, 1100] average: " + avg1 + " (Expected: 1050.0)");
        System.out.println("Result: " + (Math.abs(avg1 - 1050.0) < 0.01 ? "PASS" : "FAIL"));
        
        // Test: Party of [1000, 1000, 1100] -> avg 1033.33...
        Player p3 = new Player("p3", 1000, "P3", Region.NA);
        Party party2 = new Party("PARTY2", p1);
        party2.addMember(p2, false);
        party2.addMember(p3, false);
        double avg2 = party2.getAverageMMR();
        double expected2 = (1000 + 1000 + 1100) / 3.0;
        System.out.println("Party [1000, 1000, 1100] average: " + avg2 + " (Expected: " + expected2 + ")");
        System.out.println("Result: " + (Math.abs(avg2 - expected2) < 0.01 ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 3: QueueTicket - compareTo (priority)
     */
    private void testQueueTicketPriority() {
        printTestHeader("QueueTicket: compareTo (priority by wait time)");
        
        // Create two tickets with different queue times
        Player p1 = new Player("p1", 1500, "P1", Region.NA);
        Player p2 = new Player("p2", 1500, "P2", Region.NA);
        Party party1 = new Party("PARTY1", p1);
        Party party2 = new Party("PARTY2", p2);
        
        // Create ticketA first
        QueueTicket ticketA = new QueueTicket(party1, "FIVE_VS_FIVE", "T1");
        
        // Wait a bit
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Create ticketB later
        QueueTicket ticketB = new QueueTicket(party2, "FIVE_VS_FIVE", "T2");
        
        // Add ticketB then ticketA to PriorityQueue
        java.util.PriorityQueue<QueueTicket> queue = new java.util.PriorityQueue<>();
        queue.offer(ticketB);
        queue.offer(ticketA);
        
        // poll() should return ticketA (earlier time = higher priority)
        QueueTicket first = queue.poll();
        System.out.println("First ticket from queue: " + first.getTicketID());
        System.out.println("Expected: T1 (earlier queue time)");
        System.out.println("Result: " + (first.getTicketID().equals("T1") ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Service Logic Tests (Integration & Scenarios)
     */
    private void testServiceLogicTests() {
        System.out.println("--- SERVICE LOGIC TESTS (Integration & Scenarios) ---\n");
        
        testQueueingValidations();
        testHappyPathMatch();
        testTeamAssemblyMatch();
        testUnbalancedMatch();
        testLeftoverLogic();
        
        System.out.println();
    }
    
    /**
     * Test 4: Queueing Validations
     */
    private void testQueueingValidations() {
        printTestHeader("Queueing Validations");
        
        // Reset service
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
        
        // Test: Party too large for mode
        Player p1 = new Player("p1", 1500, "P1", Region.NA);
        Player p2 = new Player("p2", 1500, "P2", Region.NA);
        Player p3 = new Player("p3", 1500, "P3", Region.NA);
        Player p4 = new Player("p4", 1500, "P4", Region.NA);
        playerDatabase.registerPlayer(p1);
        playerDatabase.registerPlayer(p2);
        playerDatabase.registerPlayer(p3);
        playerDatabase.registerPlayer(p4);
        
        Party largeParty = new Party("LARGE", p1);
        largeParty.addMember(p2, false);
        largeParty.addMember(p3, false);
        largeParty.addMember(p4, false);
        
        boolean rejected = !matchmakingService.queueParty(largeParty, GameMode.THREE_VS_THREE);
        System.out.println("4-person party rejected from 3v3 queue: " + (rejected ? "PASS" : "FAIL"));
        
        // Test: Player already IN_GAME
        Player inGamePlayer = new Player("inGame", 1500, "IG", Region.NA);
        playerDatabase.registerPlayer(inGamePlayer);
        inGamePlayer.setStatus(PlayerStatus.IN_GAME);
        Party inGameParty = new Party("INGAME", inGamePlayer);
        boolean rejected2 = !matchmakingService.queueParty(inGameParty, GameMode.ONE_VS_ONE);
        System.out.println("Party with IN_GAME player rejected: " + (rejected2 ? "PASS" : "FAIL"));
        
        // Test: Queue parties for different modes
        Player p5 = new Player("p5", 1500, "P5", Region.NA);
        Player p6 = new Player("p6", 1500, "P6", Region.NA);
        playerDatabase.registerPlayer(p5);
        playerDatabase.registerPlayer(p6);
        
        Party party1v1 = new Party("P1V1", p5);
        Party party3v3 = new Party("P3V3", p6);
        
        matchmakingService.queueParty(party1v1, GameMode.ONE_VS_ONE);
        matchmakingService.queueParty(party3v3, GameMode.THREE_VS_THREE);
        
        int size1v1 = matchmakingService.getQueueSize(GameMode.ONE_VS_ONE);
        int size3v3 = matchmakingService.getQueueSize(GameMode.THREE_VS_THREE);
        int size5v5 = matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE);
        
        System.out.println("1v1 queue size: " + size1v1 + " (Expected: 1) - " + (size1v1 == 1 ? "PASS" : "FAIL"));
        System.out.println("3v3 queue size: " + size3v3 + " (Expected: 1) - " + (size3v3 == 1 ? "PASS" : "FAIL"));
        System.out.println("5v5 queue size: " + size5v5 + " (Expected: 0) - " + (size5v5 == 0 ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 5: "Happy Path" Match
     */
    private void testHappyPathMatch() {
        printTestHeader("Happy Path Match: Two 5-person parties with similar MMR");
        
        // Reset service
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
        
        // Create two 5-person parties with similar MMR (~1500)
        Party partyA = createPartyWithMMR("PARTY_A", 1500, 5, false);
        Party partyB = createPartyWithMMR("PARTY_B", 1510, 5, false);
        
        // Queue both parties
        matchmakingService.queueParty(partyA, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(partyB, GameMode.FIVE_VS_FIVE);
        
        System.out.println("Before createMatches():");
        System.out.println("  5v5 queue size: " + matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE));
        
        // Run matchmaking
        matchmakingService.createMatches();
        
        System.out.println("After createMatches():");
        int queueSize = matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE);
        int activeMatches = matchmakingService.getActiveMatches().size();
        
        System.out.println("  5v5 queue size: " + queueSize + " (Expected: 0)");
        System.out.println("  Active matches: " + activeMatches + " (Expected: 1)");
        
        // Check player statuses
        boolean allInGame = true;
        for (Player player : partyA.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_GAME) {
                allInGame = false;
                break;
            }
        }
        for (Player player : partyB.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_GAME) {
                allInGame = false;
                break;
            }
        }
        
        System.out.println("  All players IN_GAME: " + (allInGame ? "PASS" : "FAIL"));
        System.out.println("  Overall: " + (queueSize == 0 && activeMatches == 1 && allInGame ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 6: Team Assembly Match
     */
    private void testTeamAssemblyMatch() {
        printTestHeader("Team Assembly Match: Multiple parties forming 5v5");
        
        // Reset service
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
        
        // Create parties: [3-person] + [2-person] vs [1-person] + [4-person]
        Party party3 = createPartyWithMMR("PARTY_3", 1500, 3, false);
        Party party2 = createPartyWithMMR("PARTY_2", 1500, 2, false);
        Party party1 = createPartyWithMMR("PARTY_1", 1500, 1, false);
        Party party4 = createPartyWithMMR("PARTY_4", 1500, 4, false);
        
        // Queue all parties
        matchmakingService.queueParty(party3, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(party2, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(party1, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(party4, GameMode.FIVE_VS_FIVE);
        
        System.out.println("Queued: 3-person, 2-person, 1-person, 4-person parties");
        
        // Run matchmaking
        matchmakingService.createMatches();
        
        int queueSize = matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE);
        int activeMatches = matchmakingService.getActiveMatches().size();
        
        // Count players in game
        int playersInGame = 0;
        for (Player player : party3.getMembers()) {
            if (player.getStatus() == PlayerStatus.IN_GAME) playersInGame++;
        }
        for (Player player : party2.getMembers()) {
            if (player.getStatus() == PlayerStatus.IN_GAME) playersInGame++;
        }
        for (Player player : party1.getMembers()) {
            if (player.getStatus() == PlayerStatus.IN_GAME) playersInGame++;
        }
        for (Player player : party4.getMembers()) {
            if (player.getStatus() == PlayerStatus.IN_GAME) playersInGame++;
        }
        
        System.out.println("After createMatches():");
        System.out.println("  5v5 queue size: " + queueSize);
        System.out.println("  Active matches: " + activeMatches + " (Expected: 1)");
        System.out.println("  Players IN_GAME: " + playersInGame + " (Expected: 10)");
        System.out.println("  Overall: " + (activeMatches == 1 && playersInGame == 10 ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 7: Unbalanced Match (No Dynamic Tolerance)
     */
    private void testUnbalancedMatch() {
        printTestHeader("Unbalanced Match: Very different MMRs (should not match)");
        
        // Reset service
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
        
        // Create two 5-person parties with very different MMRs
        Party lowMMRParty = createPartyWithMMR("LOW_MMR", 500, 5, false);
        Party highMMRParty = createPartyWithMMR("HIGH_MMR", 3000, 5, false);
        
        // Queue both parties
        matchmakingService.queueParty(lowMMRParty, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(highMMRParty, GameMode.FIVE_VS_FIVE);
        
        System.out.println("Queued: 5-person party (500 MMR) and 5-person party (3000 MMR)");
        
        // Run matchmaking
        matchmakingService.createMatches();
        
        int queueSize = matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE);
        int activeMatches = matchmakingService.getActiveMatches().size();
        
        // Check that all players are still IN_QUEUE
        boolean allInQueue = true;
        for (Player player : lowMMRParty.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_QUEUE) {
                allInQueue = false;
                break;
            }
        }
        for (Player player : highMMRParty.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_QUEUE) {
                allInQueue = false;
                break;
            }
        }
        
        System.out.println("After createMatches():");
        System.out.println("  5v5 queue size: " + queueSize + " (Expected: 2)");
        System.out.println("  Active matches: " + activeMatches + " (Expected: 0)");
        System.out.println("  All players still IN_QUEUE: " + (allInQueue ? "PASS" : "FAIL"));
        System.out.println("  Overall: " + (queueSize == 2 && activeMatches == 0 && allInQueue ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Test 8: Leftover Logic
     */
    private void testLeftoverLogic() {
        printTestHeader("Leftover Logic: Extra party remains in queue");
        
        // Reset service
        playerDatabase = new PlayerDatabase();
        matchmakingService = new MatchmakingService(playerDatabase);
        
        // Create enough for one full 5v5 match + one extra 3-person party
        Party partyA = createPartyWithMMR("PARTY_A", 1500, 5, false);
        Party partyB = createPartyWithMMR("PARTY_B", 1500, 5, false);
        Party partyLeftover = createPartyWithMMR("PARTY_LEFT", 1500, 3, false);
        
        // Queue all parties
        matchmakingService.queueParty(partyA, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(partyB, GameMode.FIVE_VS_FIVE);
        matchmakingService.queueParty(partyLeftover, GameMode.FIVE_VS_FIVE);
        
        System.out.println("Queued: Two 5-person parties + one 3-person party");
        
        // Run matchmaking
        matchmakingService.createMatches();
        
        int queueSize = matchmakingService.getQueueSize(GameMode.FIVE_VS_FIVE);
        int activeMatches = matchmakingService.getActiveMatches().size();
        
        // Check that leftover party is still in queue
        boolean leftoverInQueue = true;
        for (Player player : partyLeftover.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_QUEUE) {
                leftoverInQueue = false;
                break;
            }
        }
        
        // Check that matched players are IN_GAME
        boolean matchedInGame = true;
        for (Player player : partyA.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_GAME) {
                matchedInGame = false;
                break;
            }
        }
        for (Player player : partyB.getMembers()) {
            if (player.getStatus() != PlayerStatus.IN_GAME) {
                matchedInGame = false;
                break;
            }
        }
        
        System.out.println("After createMatches():");
        System.out.println("  5v5 queue size: " + queueSize + " (Expected: 1)");
        System.out.println("  Active matches: " + activeMatches + " (Expected: 1)");
        System.out.println("  Leftover party still IN_QUEUE: " + (leftoverInQueue ? "PASS" : "FAIL"));
        System.out.println("  Matched players IN_GAME: " + (matchedInGame ? "PASS" : "FAIL"));
        System.out.println("  Overall: " + (queueSize == 1 && activeMatches == 1 && leftoverInQueue && matchedInGame ? "PASS" : "FAIL"));
        
        System.out.println();
    }
    
    /**
     * Helper method to create a party with specified MMR and size.
     */
    private Party createPartyWithMMR(String partyID, int baseMMR, int size, boolean isCompetitive) {
        if (size < 1) return null;
        
        Player leader = new Player("leader_" + partyID, baseMMR, "L" + partyID, Region.NA);
        playerDatabase.registerPlayer(leader);
        Party party = new Party(partyID, leader);
        
        for (int i = 1; i < size; i++) {
            Player member = new Player("member_" + partyID + "_" + i, baseMMR, "M" + partyID + i, Region.NA);
            playerDatabase.registerPlayer(member);
            party.addMember(member, isCompetitive);
        }
        
        return party;
    }
    
    /**
     * Helper method to print test headers.
     */
    private void printTestHeader(String testName) {
        System.out.println("Test " + testNumber + ": " + testName);
        System.out.println("----------------------------------------");
        testNumber++;
    }
}

