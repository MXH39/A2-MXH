import java.util.ArrayList;
import java.util.List;

/**
 * Ride is a mechanical attraction such as a roller coaster or carousel.
 *
 * <p>A ride only runs a cycle when it is worth running: it needs an operator,
 * at least one waiting visitor, and it must not be closed for inspection.
 * Rides are technical equipment, so they MUST be inspected regularly -
 * therefore Ride implements the {@link Inspectable} contract.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** Whether the ride is currently closed for a safety inspection. */
    private boolean closedForInspection;

    /** Inspection results recorded so far. */
    private List<String> inspectionRecords;

    /**
     * Creates a ride that starts open and un-inspected.
     *
     * @param id                 unique identifier, e.g. "R1"
     * @param name               display name, e.g. "Thunder River"
     * @param maxVisitorsPerCycle how many riders the ride takes per cycle
     */
    public Ride(String id, String name, int maxVisitorsPerCycle) {
        super(id, name, maxVisitorsPerCycle);
        this.closedForInspection = false;
        this.inspectionRecords = new ArrayList<String>();
    }

    /**
     * Stores one inspection result and logs it to the console.
     *
     * @param resultNotes a short description of the inspection outcome
     */
    @Override
    public void recordInspectionResult(String resultNotes) {
        inspectionRecords.add(resultNotes);
        System.out.println("[INSPECTION] Result recorded for " + getDescription()
                + ": " + resultNotes);
    }

    /**
     * Closes the ride for the duration of an inspection.
     */
    @Override
    public void closeForInspection() {
        closedForInspection = true;
    }

    /**
     * Reopens the ride after an inspection.
     */
    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
    }

    /**
     * Reports whether the ride is currently open for riders.
     *
     * @return true if open, false if closed for inspection
     */
    @Override
    public boolean isOpen() {
        return !closedForInspection;
    }

    /**
     * Returns a short description used in log messages.
     *
     * @return a description such as "Ride R1 (Thunder River)"
     */
    @Override
    public String getDescription() {
        return "Ride " + getId() + " (" + getName() + ")";
    }

    /**
     * Runs one cycle of the ride, following the RIDE-SPECIFIC rules: a ride
     * runs only when it is worth running, i.e. when it has an operator, at
     * least one waiting visitor, and it is not closed for inspection.
     * Otherwise the cycle is refused and the reason is printed.
     */
    @Override
    public void runCycle() {
        if (!hasOperator()) {
            System.out.println("[CYCLE] " + getDescription()
                    + " REFUSED to run: no operator assigned.");
            return;
        }
        if (closedForInspection) {
            System.out.println("[CYCLE] " + getDescription()
                    + " REFUSED to run: closed for safety inspection.");
            return;
        }
        if (getWaitingQueue().isEmpty()) {
            System.out.println("[CYCLE] " + getDescription()
                    + " REFUSED to run: nobody is waiting in the queue.");
            return;
        }
        // All rules passed - run the shared cycle mechanics.
        serveCycle(getMaxVisitorsPerCycle());
    }

    /**
     * Returns a readable description showing all current details.
     *
     * @return a string describing the ride, its operator and its state
     */
    @Override
    public String toString() {
        return super.toString() + ", currently "
                + (closedForInspection ? "CLOSED for inspection" : "open")
                + ", " + inspectionRecords.size() + " inspection record(s)";
    }
}
