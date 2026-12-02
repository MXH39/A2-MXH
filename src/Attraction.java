/**
 * Attraction is the abstract base class shared by all park attractions.
 *
 * <p>Every attraction - whether a ride or a show - shares the same core:
 * a unique identifier, a name, an assigned staff operator, a waiting queue
 * and a service history. That shared state and behaviour is written ONCE here
 * so that each concrete type reuses it. Because the class is abstract, nobody
 * can create a "generic attraction" that is neither a ride nor a show -
 * only concrete subclasses can be instantiated.</p>
 *
 * <p>The one thing that genuinely differs between ride and show is the rule
 * for whether a cycle may run. That rule is left abstract here and supplied
 * by each subclass (see Part 5).</p>
 *
 * @author A2 student
 * @version 1.0
 */
public abstract class Attraction {

    /** Unique identifier of this attraction, e.g. "R1" or "S1". */
    private String id;

    /** Display name of this attraction, e.g. "Thunder River". */
    private String name;

    /** The staff member currently operating this attraction (may be null). */
    private Staff operator;

    /**
     * Visitors waiting for this attraction, strictly in arrival order.
     *
     * <p>A LinkedList is used because visitors are served strictly FIFO
     * (first in, first out): adding to the tail and removing from the head
     * are both cheap O(1) operations, and there is no fixed upper limit on
     * how many visitors may wait. A LinkedList models this queue behaviour
     * more naturally than an array-based list, whose head removal would
     * shift every remaining element.</p>
     */
    private java.util.LinkedList<Visitor> waitingQueue;

    /**
     * Visitors already served by this attraction, in the order they were
     * served. The same visitor can legitimately appear more than once
     * (served in several cycles), so this is a list, not a set.
     *
     * <p>An ArrayList is used because the history only ever grows by
     * appending, and it must be traversed end to end for display and
     * sorted on demand - both are what an array-backed list does best.</p>
     */
    private java.util.ArrayList<Visitor> serviceHistory;

    /**
     * The maximum number of visitors this attraction can serve in ONE cycle.
     * Different attractions have different capacities, so each object
     * stores its own value.
     */
    private int maxVisitorsPerCycle;

    /**
     * How many cycles this attraction has completed today.
     * An empty show still counts as one cycle, so this counter is
     * incremented for every cycle that actually runs.
     */
    private int cycleCount;

    /**
     * Creates an attraction with no operator assigned yet.
     *
     * @param id                 unique identifier, e.g. "R1"
     * @param name               display name, e.g. "Thunder River"
     * @param maxVisitorsPerCycle how many visitors this attraction serves
     *                           in a single cycle
     */
    public Attraction(String id, String name, int maxVisitorsPerCycle) {
        this.id = id;
        this.name = name;
        this.operator = null;
        this.waitingQueue = new java.util.LinkedList<Visitor>();
        this.serviceHistory = new java.util.ArrayList<Visitor>();
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
        this.cycleCount = 0;
    }

    /**
     * Assigns a staff member as the operator of this attraction.
     * An attraction cannot serve any cycle without an operator.
     *
     * @param operator the staff member to assign
     */
    public void assignOperator(Staff operator) {
        this.operator = operator;
        System.out.println("[OPERATOR] " + operator.getName() + " (Staff #"
                + operator.getId() + ") is now operating " + getDescription());
    }

    /**
     * Removes the current operator from this attraction.
     */
    public void removeOperator() {
        if (operator != null) {
            System.out.println("[OPERATOR] " + operator.getName()
                    + " no longer operates " + getDescription());
            operator = null;
        } else {
            System.out.println("[OPERATOR] " + getDescription()
                    + " has no operator to remove.");
        }
    }

    /**
     * Restores an operator during park loading (Part 7). Unlike
     * assignOperator, this is intended for rebuilding saved state.
     *
     * @param operator the staff member to restore as operator
     */
    public void restoreOperator(Staff operator) {
        this.operator = operator;
        System.out.println("[RESTORE] " + operator.getName() + " restored as operator of "
                + getDescription());
    }

    /**
     * Appends a visitor directly to the service history without serving them
     * from a queue. Used when restoring a park from a backup file.
     *
     * @param visitor the visitor to add to the history
     */
    public void addVisitorToHistory(Visitor visitor) {
        serviceHistory.add(visitor);
        System.out.println("[RESTORE] " + visitor.getName() + " added to history of "
                + getDescription());
    }

    /**
     * Sets the cycle count during park loading (Part 7).
     *
     * @param count the cycle count read from the backup
     */
    public void setCycleCount(int count) {
        this.cycleCount = count;
    }

    /**
     * Reports whether an operator is currently assigned.
     *
     * @return true if an operator is assigned
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Adds a visitor to the tail of this attraction's waiting queue.
     * Visitors are served strictly in arrival order, so new arrivals always
     * join at the end.
     *
     * @param visitor the visitor who wants to wait for this attraction
     */
    public void addVisitorToQueue(Visitor visitor) {
        waitingQueue.addLast(visitor);
        System.out.println("[QUEUE] " + visitor.getName() + " (Visitor #"
                + visitor.getId() + ") joined the waiting queue of "
                + getDescription() + ". Waiting: " + waitingQueue.size());
    }

    /**
     * Removes and returns the next visitor to be served - the one at the
     * head of the queue, i.e. the earliest arrival.
     *
     * @return the next waiting visitor, or null if the queue is empty
     */
    public Visitor serveNextVisitor() {
        if (waitingQueue.isEmpty()) {
            System.out.println("[QUEUE] " + getDescription()
                    + ": nobody is waiting, no visitor can be served.");
            return null;
        }
        Visitor next = waitingQueue.removeFirst();
        System.out.println("[QUEUE] " + next.getName() + " (Visitor #"
                + next.getId() + ") is the next to be served by "
                + getDescription());
        return next;
    }

    /**
     * Displays every visitor currently waiting for this attraction,
     * in arrival order.
     */
    public void displayWaitingVisitors() {
        System.out.println("[QUEUE] Waiting queue of " + getDescription()
                + " (" + waitingQueue.size() + " waiting):");
        if (waitingQueue.isEmpty()) {
            System.out.println("  (nobody is waiting)");
        } else {
            // A for-each walk over the LinkedList visits the visitors in
            // queue order, from the head (earliest arrival) to the tail.
            int position = 1;
            for (Visitor v : waitingQueue) {
                System.out.println("  " + position + ". " + v);
                position++;
            }
        }
    }

    /**
     * Reports how many visitors are currently waiting.
     *
     * @return the number of waiting visitors
     */
    public int getWaitingCount() {
        return waitingQueue.size();
    }

    /**
     * Gets (read-only use) the internal waiting queue of this attraction.
     *
     * @return the waiting queue in arrival order
     */
    public java.util.LinkedList<Visitor> getWaitingQueue() {
        return waitingQueue;
    }

    /**
     * Records that this attraction has served the given visitor by appending
     * the visitor to the service history.
     *
     * @param visitor the visitor who has just been served
     */
    public void recordVisitorToHistory(Visitor visitor) {
        serviceHistory.add(visitor);
        System.out.println("[HISTORY] " + visitor.getName() + " (Visitor #"
                + visitor.getId() + ") recorded as served by "
                + getDescription() + ". Total served: " + serviceHistory.size());
    }

    /**
     * Reports whether the given visitor already appears in the service
     * history. The contains() check relies on Visitor.equals, which treats
     * two visitors with the same id as the same person.
     *
     * @param visitor the visitor to look for
     * @return true if the visitor has been served here before
     */
    public boolean isInHistory(Visitor visitor) {
        return serviceHistory.contains(visitor);
    }

    /**
     * Reports the total number of served visitors ("seats") recorded in the
     * history. The same visitor served twice counts as two seats.
     *
     * @return the number of service records in the history
     */
    public int getHistorySize() {
        return serviceHistory.size();
    }

    /**
     * Displays every served visitor in the order they were actually served.
     */
    public void displayHistory() {
        System.out.println("[HISTORY] Service history of " + getDescription()
                + " (" + serviceHistory.size() + " served):");
        if (serviceHistory.isEmpty()) {
            System.out.println("  (nobody served yet)");
        } else {
            int position = 1;
            for (Visitor v : serviceHistory) {
                System.out.println("  " + position + ". " + v);
                position++;
            }
        }
    }

    /**
     * Displays the service history sorted by visitor age (youngest first).
     *
     * <p>The sorting uses the natural ordering of Visitor (its compareTo by
     * age from Part 1). The history itself is NOT re-ordered: a copy is
     * sorted so the original service order is preserved.</p>
     */
    public void displayHistorySortedByAge() {
        java.util.ArrayList<Visitor> copy = new java.util.ArrayList<Visitor>(serviceHistory);
        java.util.Collections.sort(copy); // natural order = by age
        System.out.println("[HISTORY] " + getDescription()
                + " history sorted by age:");
        for (Visitor v : copy) {
            System.out.println("  " + v);
        }
    }

    /**
     * Displays the service history sorted by visitor name, breaking ties by
     * age, using the external VisitorNameAgeComparator.
     *
     * <p>This is the second, independent ordering requested by management;
     * it reuses the same history data without modifying it.</p>
     */
    public void displayHistorySortedByNameThenAge() {
        java.util.ArrayList<Visitor> copy = new java.util.ArrayList<Visitor>(serviceHistory);
        java.util.Collections.sort(copy, new VisitorNameAgeComparator());
        System.out.println("[HISTORY] " + getDescription()
                + " history sorted by name (ties broken by age):");
        for (Visitor v : copy) {
            System.out.println("  " + v);
        }
    }

    /**
     * Gets (read-only use) the service history of this attraction.
     *
     * @return the served visitors in service order
     */
    public java.util.ArrayList<Visitor> getServiceHistory() {
        return serviceHistory;
    }

    /**
     * Reports how many cycles this attraction has completed today.
     *
     * @return the completed cycle count
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Gets the maximum number of visitors served per cycle.
     *
     * @return the per-cycle capacity of this attraction
     */
    public int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    /**
     * Runs ONE cycle of this attraction.
     *
     * <p>The shared mechanics (taking visitors from the head of the queue,
     * moving them into the history, counting the cycle) are implemented once
     * in the shared helper below, but the RULE for whether a cycle may run
     * at all is different for rides and shows - so this method is abstract
     * and each subclass supplies its own rules by calling the helper.</p>
     */
    public abstract void runCycle();

    /**
     * Shared cycle mechanics used by every attraction type: removes up to
     * {@code count} visitors from the head of the waiting queue, records
     * each of them in the service history, and increments the cycle counter.
     *
     * @param count the number of visitors to serve in this cycle (the
     *              attraction serves fewer if fewer are waiting)
     */
    protected void serveCycle(int count) {
        // Never serve more visitors than are actually waiting.
        int serving = Math.min(count, waitingQueue.size());
        System.out.println("[CYCLE] " + getDescription() + " starts a cycle, serving "
                + serving + " visitor(s) (capacity " + maxVisitorsPerCycle + ").");

        // Take the earliest arrivals from the queue head and move them
        // into the service history, one by one.
        for (int i = 0; i < serving; i++) {
            Visitor served = serveNextVisitor();
            recordVisitorToHistory(served);
        }

        // Every completed cycle is counted, even an empty show cycle.
        cycleCount++;
        System.out.println("[CYCLE] " + getDescription() + " completed cycle #"
                + cycleCount + ". Total cycles today: " + cycleCount);
    }

    /**
     * Gets the unique identifier of this attraction.
     * @return the attraction id
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the display name of this attraction.
     * @return the attraction name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the currently assigned operator.
     * @return the operator, or null if none is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Returns a short description used in log messages,
     * e.g. "Ride R1 (Thunder River)".
     *
     * @return a short description of this attraction
     */
    public String getDescription() {
        return "Attraction " + id + " (" + name + ")";
    }

    /**
     * Returns a readable description showing all current details.
     *
     * @return a string describing the attraction and its operator
     */
    @Override
    public String toString() {
        String operatorText = (operator == null) ? "none" : operator.getName();
        return getDescription() + " - operator: " + operatorText;
    }
}
