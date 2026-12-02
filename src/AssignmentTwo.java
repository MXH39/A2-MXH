/**
 * AssignmentTwo is the main demonstration class for PROG2004 Assessment 2.
 *
 * <p>There is no user interface: the main method runs a scripted simulation
 * that creates objects and calls their behaviour, printing every state change
 * to the console. The console output is the only window into the system, so
 * every method that changes state logs a clear message.</p>
 *
 * <p>The main method is divided into eight logical sections, one per part of
 * the assignment:</p>
 * <ol>
 *   <li>Part 1 - Park people modelling</li>
 *   <li>Part 2 - Park attraction modelling</li>
 *   <li>Part 3 - Waiting queue</li>
 *   <li>Part 4 - Service history</li>
 *   <li>Part 5 - Attraction operation</li>
 *   <li>Part 6 - Park management</li>
 *   <li>Part 7 - Backup and restore</li>
 *   <li>Part 8 - Concurrent operation</li>
 * </ol>
 *
 * @author A2 student
 * @version 1.0
 */
public class AssignmentTwo {

    /**
     * Program entry point: runs the scripted demonstration of all eight parts.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {

        // ================================================================
        // PART 1: PARK PEOPLE MODELLING
        // Creates staff and visitors, prints them, and shows that visitors
        // can be sorted by age.
        // ================================================================
        System.out.println("========== PART 1: PARK PEOPLE ==========");

        // Two staff members - one uses the full constructor, one the
        // constructor with the default role.
        Staff alice = new Staff(1, "Alice", 30, "Ride Operator");
        Staff bob = new Staff(2, "Bob", 45);
        System.out.println(alice);
        System.out.println(bob);

        // Three visitors with different ages.
        Visitor charlie = new Visitor(101, "Charlie", 25);
        Visitor diana = new Visitor(102, "Diana", 19);
        Visitor edward = new Visitor(103, "Edward", 32);
        System.out.println(charlie);
        System.out.println(diana);
        System.out.println(edward);

        // Visitors are Comparable by age, so they can be sorted directly.
        java.util.List<Visitor> visitors = new java.util.ArrayList<Visitor>();
        visitors.add(charlie);
        visitors.add(diana);
        visitors.add(edward);
        java.util.Collections.sort(visitors);
        System.out.println("Visitors sorted by age:");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        // Identity check: two Visitor objects with the same id are the same
        // person (equals/hashCode are based on the id only).
        Visitor charlieClone = new Visitor(101, "Charlie Duplicate", 99);
        System.out.println("Same person? " + charlie.equals(charlieClone)
                + "  (both have id 101)");
        System.out.println();

        // ================================================================
        // PART 2: PARK ATTRACTION MODELLING
        // Creates a ride, a show and a toilet, assigns/removes operators,
        // and performs inspections on a ride and a toilet via the
        // Inspectable interface.
        // ================================================================
        System.out.println("========== PART 2: ATTRACTIONS ==========");

        // One ride (3 riders per cycle), one show (50 seats per performance)
        // and one toilet.
        Ride rollerCoaster = new Ride("R1", "Thunder Coaster", 3);
        Show magicShow = new Show("S1", "Magic Parade", 50);
        Toilet northToilet = new Toilet(1, "North Plaza");
        System.out.println(rollerCoaster);
        System.out.println(magicShow);
        System.out.println(northToilet);

        // Assign an operator to each attraction.
        rollerCoaster.assignOperator(alice);
        magicShow.assignOperator(bob);

        // Remove an operator to prove the association can be undone.
        magicShow.removeOperator();
        System.out.println(magicShow);
        System.out.println();

        // Staff can inspect ANY Inspectable thing - a ride and a toilet -
        // through the same method, because both implement Inspectable.
        // The ride is closed while the inspection runs and reopened after.
        System.out.println("Before inspection, ride open? " + rollerCoaster.isOpen());
        alice.performInspection(rollerCoaster, "Brakes and restraints checked: PASS");
        System.out.println("After inspection, ride open? " + rollerCoaster.isOpen());
        System.out.println();

        alice.performInspection(northToilet, "Hygiene and supplies checked: PASS");
        System.out.println(northToilet);
        System.out.println();

        // ================================================================
        // PART 3: WAITING QUEUE
        // Demonstrates the FIFO waiting queue of an attraction: visitors
        // join in arrival order, the next visitor to be served is always
        // the earliest arrival, and the queue can be displayed at any time.
        // ================================================================
        System.out.println("========== PART 3: WAITING QUEUE ==========");

        // Several visitors join the ride's waiting queue. There is no upper
        // limit on how many may wait - visitors decide for themselves.
        rollerCoaster.addVisitorToQueue(charlie);
        rollerCoaster.addVisitorToQueue(diana);
        rollerCoaster.addVisitorToQueue(edward);
        rollerCoaster.displayWaitingVisitors();

        // The earliest arrival (Charlie) is served first - strict FIFO.
        Visitor next = rollerCoaster.serveNextVisitor();
        System.out.println("Served next: " + next);
        rollerCoaster.displayWaitingVisitors();

        // A show queue works exactly the same way.
        magicShow.addVisitorToQueue(diana);
        magicShow.addVisitorToQueue(charlie);
        magicShow.displayWaitingVisitors();
        System.out.println();

        // ================================================================
        // PART 4: SERVICE HISTORY
        // Demonstrates the served-visitor history of an attraction:
        // recording visitors, membership checks, totals, and two different
        // sorted views of the same history.
        // ================================================================
        System.out.println("========== PART 4: SERVICE HISTORY ==========");

        // Record some served visitors (in real operation this happens when a
        // cycle runs - see Part 5). A visitor served twice appears twice,
        // which is legitimate: two seats were used.
        rollerCoaster.recordVisitorToHistory(charlie);
        rollerCoaster.recordVisitorToHistory(diana);
        rollerCoaster.recordVisitorToHistory(charlie);

        // Membership check relies on Visitor.equals (same id = same person).
        System.out.println("Has Charlie been served here? "
                + rollerCoaster.isInHistory(charlie));
        System.out.println("Has Edward been served here? "
                + rollerCoaster.isInHistory(edward));
        System.out.println("Total served (seats): " + rollerCoaster.getHistorySize());

        // Display in three views: actual service order and two sorted views.
        rollerCoaster.displayHistory();
        rollerCoaster.displayHistorySortedByAge();
        rollerCoaster.displayHistorySortedByNameThenAge();
        System.out.println();

        // ================================================================
        // PART 5: ATTRACTION OPERATION
        // Demonstrates cycle-based service: the ride follows its own rules
        // (refuses when empty/closed/unstaffed), the show performs even for
        // an empty audience, and both count their completed cycles.
        // ================================================================
        System.out.println("========== PART 5: ATTRACTION OPERATION ==========");

        // Fresh queues for the operation demo.
        rollerCoaster.addVisitorToQueue(charlie);
        rollerCoaster.addVisitorToQueue(diana);
        rollerCoaster.addVisitorToQueue(edward);
        rollerCoaster.addVisitorToQueue(new Visitor(104, "Fiona", 41));

        // 1) A ride refuses to run without an operator.
        rollerCoaster.removeOperator();
        rollerCoaster.runCycle();

        // 2) Assign the operator back - now the cycle succeeds and takes the
        //    first 3 waiting visitors (capacity 3) into the history.
        rollerCoaster.assignOperator(alice);
        rollerCoaster.runCycle();
        rollerCoaster.displayWaitingVisitors();
        rollerCoaster.displayHistory();
        System.out.println("Cycles completed by ride: " + rollerCoaster.getCycleCount());

        // 3) The ride refuses to run while it is closed for an inspection,
        //    even with an operator and waiting visitors.
        rollerCoaster.closeForInspection();
        rollerCoaster.runCycle();
        rollerCoaster.reopenAfterInspection();

        // 4) Empty-queue refusal: run until nobody is waiting.
        rollerCoaster.runCycle(); // serves the last waiting visitor(s)
        rollerCoaster.runCycle(); // now the queue is empty -> refused
        System.out.println("Cycles completed by ride: " + rollerCoaster.getCycleCount());

        // 5) The show performs even with NOBODY waiting (empty performance
        //    still counts as a cycle) - a key difference from rides.
        magicShow.assignOperator(bob);
        System.out.println("Show queue size before cycle: " + magicShow.getWaitingCount());
        magicShow.runCycle();
        System.out.println("Cycles completed by show: " + magicShow.getCycleCount());
        System.out.println();

        // ================================================================
        // PART 6: PARK MANAGEMENT
        // Demonstrates a park object holding several attractions: one-step
        // lookup by id, per-attraction seat counts, and the park-wide count
        // of DISTINCT visitors (same visitor counted only once).
        // ================================================================
        System.out.println("========== PART 6: PARK MANAGEMENT ==========");

        // A second ride joins the park so more than one attraction exists.
        Ride ferrisWheel = new Ride("R2", "Sky Wheel", 4);
        ferrisWheel.assignOperator(bob);
        ferrisWheel.addVisitorToQueue(charlie);
        ferrisWheel.addVisitorToQueue(new Visitor(105, "George", 28));

        // The park registers attractions of different types under one roof.
        Park park = new Park("Sunshine World");
        park.registerAttraction(rollerCoaster);
        park.registerAttraction(magicShow);
        park.registerAttraction(ferrisWheel);
        park.registerAttraction(rollerCoaster); // duplicate id -> politely refused

        // One-step retrieval by id via the HashMap.
        Attraction found = park.findAttraction("S1");
        park.findAttraction("X9"); // unknown id -> clear failure message

        // Per-attraction statistics...
        park.reportVisitorsPerAttraction();

        // ...and the park-wide DISTINCT visitor count. Charlie appears in
        // several histories, but the HashSet-based count reports him once.
        park.countTotalDistinctVisitors();
        System.out.println();

        // ================================================================
        // PART 7: BACKUP AND RESTORE
        // Saves the park (attractions, operators, queues, histories) to a
        // text file, loads it into a brand-new park, and proves the program
        // survives a missing file and a corrupted line.
        // ================================================================
        System.out.println("========== PART 7: BACKUP AND RESTORE ==========");

        // Give the ferris wheel some served visitors so every part of the
        // state (operator, queue, history, cycles) has data to save.
        ferrisWheel.runCycle();

        String backupFile = "park_backup.txt";

        // 1) Save the park. Success is confirmed with a clear message.
        ParkPersistence.savePark(park, backupFile);

        // 2) Load the backup into a brand-new park and compare the details:
        //    attractions, operators, queue sizes, history sizes, cycles.
        Park restoredPark = ParkPersistence.loadPark(backupFile);
        System.out.println(restoredPark);
        for (Attraction a : restoredPark.getAttractions().values()) {
            System.out.println("  " + a.getDescription() + " -> waiting: "
                    + a.getWaitingCount() + ", served: " + a.getHistorySize()
                    + ", cycles: " + a.getCycleCount());
        }

        // 3) Survival test: a MISSING file is reported, not a crash.
        Park missing = ParkPersistence.loadPark("no_such_file.txt");
        System.out.println("Recovered from missing file, park is: " + missing.getDescription());

        // 4) Survival test: a CORRUPTED line is skipped with a warning while
        //    the remaining lines are still restored. We append garbage to a
        //    copy of the backup and load that copy.
        String corruptedFile = "park_backup_corrupted.txt";
        ParkPersistence.savePark(park, corruptedFile);
        try {
            try (java.io.PrintWriter out =
                         new java.io.PrintWriter(new java.io.FileWriter(corruptedFile, true))) {
                out.println("RIDE,zzz,Broken Record,abc");     // bad numbers
                out.println("HISTORY,R2,99999");               // unknown visitor id
            }
        } catch (java.io.IOException e) {
            // Even preparing the corrupted test file is handled gracefully.
            System.out.println("[RESTORE] Could not prepare corrupted test file: "
                    + e.getMessage());
        }
        Park corrupted = ParkPersistence.loadPark(corruptedFile);
        System.out.println("Recovered from corrupted file: "
                + corrupted.getAttractions().size() + " attractions still restored.");
        System.out.println();

        // ================================================================
        // PART 8: CONCURRENT OPERATION
        // Several attractions run their cycles AT THE SAME TIME on a thread
        // pool instead of one after another, all updating one shared,
        // thread-safe park-wide counter.
        // ================================================================
        System.out.println("========== PART 8: CONCURRENT OPERATION ==========");

        // Plenty of fresh visitors so every concurrent cycle can serve someone.
        for (int i = 1; i <= 12; i++) {
            rollerCoaster.addVisitorToQueue(new Visitor(200 + i, "Rider" + i, 20 + i % 10));
        }
        for (int i = 1; i <= 6; i++) {
            magicShow.addVisitorToQueue(new Visitor(300 + i, "Fan" + i, 18 + i % 12));
        }
        for (int i = 1; i <= 6; i++) {
            ferrisWheel.addVisitorToQueue(new Visitor(400 + i, "Guest" + i, 22 + i % 8));
        }

        // The shared park-wide total. It MUST be thread safe: when several
        // attractions update it at the same instant, a plain int would lose
        // updates (race condition). AtomicInteger never loses a count.
        java.util.concurrent.atomic.AtomicInteger parkWideTotal =
                new java.util.concurrent.atomic.AtomicInteger(0);

        // Baseline: the histories already hold visitors served in Parts 4-7.
        // The shared counter only counts what is served from now on, so the
        // later consistency check must compare against this baseline.
        int baselineSum = 0;
        for (Attraction a : park.getAttractions().values()) {
            baselineSum += a.getHistorySize();
        }

        // Instead of manually creating one Thread per attraction, the work
        // is handed to an ExecutorService - a pool of worker threads that
        // runs all attractions in parallel.
        java.util.concurrent.ExecutorService executor =
                java.util.concurrent.Executors.newFixedThreadPool(3);
        executor.submit(new AttractionRunner(rollerCoaster, 4, parkWideTotal));
        executor.submit(new AttractionRunner(magicShow, 5, parkWideTotal));
        executor.submit(new AttractionRunner(ferrisWheel, 2, parkWideTotal));

        // No new tasks are accepted from here on...
        executor.shutdown();
        try {
            // ...and the main program WAITS here until every attraction has
            // finished, so the final total is only reported once all is done.
            if (!executor.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt(); // restore the interrupt status
        }

        // Report the final park-wide total and cross-check it against the
        // histories to prove no update was ever lost: the growth of the
        // histories during Part 8 must equal the shared counter exactly.
        System.out.println("Final park-wide total of visitors served: "
                + parkWideTotal.get());
        int historySum = 0;
        for (Attraction a : park.getAttractions().values()) {
            historySum += a.getHistorySize();
        }
        int servedDuringConcurrency = historySum - baselineSum;
        System.out.println("Cross-check (visitors added during Part 8): "
                + servedDuringConcurrency + " - "
                + (servedDuringConcurrency == parkWideTotal.get()
                ? "counter is consistent, no lost updates."
                : "MISMATCH: the shared counter was not thread safe!"));
        System.out.println();
        System.out.println("========== END OF DEMONSTRATION ==========");
    }
}
