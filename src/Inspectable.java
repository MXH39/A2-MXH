/**
 * Inspectable is a contract for anything in the park that a staff member can
 * periodically inspect for safety.
 *
 * <p>Java interfaces exist exactly for this situation: rides must be inspected,
 * toilets must be inspected, and future facilities (car park, first aid
 * station) will be too - yet these classes have nothing else in common and no
 * shared ancestor. The interface collects only what every "inspectable thing"
 * must be able to do: record the inspection result, report whether it is
 * currently open, and close/reopen itself for the duration of an inspection.
 * Nothing attraction-specific belongs in this contract.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Records the result of a safety inspection.
     *
     * @param resultNotes a short description of the inspection outcome
     */
    void recordInspectionResult(String resultNotes);

    /**
     * Closes this object so it cannot be used while an inspection is running.
     */
    void closeForInspection();

    /**
     * Reopens this object after an inspection has finished.
     */
    void reopenAfterInspection();

    /**
     * Reports whether this object is currently open for normal use.
     *
     * @return true if open, false if closed for inspection
     */
    boolean isOpen();

    /**
     * Returns a short human-readable description of this object, used in log
     * messages produced during inspections.
     *
     * @return a description such as "Ride R1 (Thunder River)"
     */
    String getDescription();
}
