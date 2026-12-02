import java.util.ArrayList;
import java.util.List;

/**
 * Toilet is an inspectable park facility that is NOT an attraction.
 *
 * <p>It deliberately shares no ancestor with Attraction - it only implements
 * the {@link Inspectable} contract. This proves the interface works between
 * otherwise unrelated types: the same Staff.performInspection() method can
 * inspect a ride and a toilet.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** Unique identifier of this toilet block (digits only). */
    private int id;

    /** Location label of this toilet block. */
    private String location;

    /** Whether the toilet is currently open for use. */
    private boolean open;

    /** Inspection results recorded so far. */
    private List<String> inspectionRecords;

    /**
     * Creates a toilet block that starts open and un-inspected.
     *
     * @param id       unique numeric identifier
     * @param location where in the park this toilet block is
     */
    public Toilet(int id, String location) {
        this.id = id;
        this.location = location;
        this.open = true;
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
     * Closes the toilet for the duration of an inspection.
     */
    @Override
    public void closeForInspection() {
        open = false;
    }

    /**
     * Reopens the toilet after an inspection.
     */
    @Override
    public void reopenAfterInspection() {
        open = true;
    }

    /**
     * Reports whether the toilet is currently open.
     *
     * @return true if open, false if closed for inspection
     */
    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns a short description used in log messages.
     *
     * @return a description such as "Toilet T1 (North Plaza)"
     */
    @Override
    public String getDescription() {
        return "Toilet T" + id + " (" + location + ")";
    }

    /**
     * Returns a readable description of this toilet showing all details.
     *
     * @return a string describing the toilet, its state and inspection count
     */
    @Override
    public String toString() {
        return "Toilet T" + id + ": located at " + location + ", currently "
                + (open ? "open" : "closed") + ", " + inspectionRecords.size()
                + " inspection record(s)";
    }
}
