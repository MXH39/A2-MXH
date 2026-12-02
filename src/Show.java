/**
 * Show is a live performance attraction on a stage.
 *
 * <p>A show runs its cycle whenever an operator (stage manager) is present -
 * even with a completely empty audience. The performers still go on stage,
 * so an empty show still counts as one completed cycle. Unlike rides, shows
 * are just performers on a stage and do NOT need safety inspections, so Show
 * deliberately does not implement Inspectable.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id                 unique identifier, e.g. "S1"
     * @param name               display name, e.g. "Magic Parade"
     * @param maxVisitorsPerCycle how many audience members can be seated
     *                           per performance
     */
    public Show(String id, String name, int maxVisitorsPerCycle) {
        super(id, name, maxVisitorsPerCycle);
    }

    /**
     * Returns a short description used in log messages.
     *
     * @return a description such as "Show S1 (Magic Parade)"
     */
    @Override
    public String getDescription() {
        return "Show " + getId() + " (" + getName() + ")";
    }

    /**
     * Runs one cycle (one performance) of the show, following the
     * SHOW-SPECIFIC rules: a show runs whenever an operator (stage manager)
     * is present, regardless of whether anyone is waiting - even a
     * completely empty performance counts as one completed cycle.
     */
    @Override
    public void runCycle() {
        if (!hasOperator()) {
            System.out.println("[CYCLE] " + getDescription()
                    + " REFUSED to run: no stage manager assigned.");
            return;
        }
        // The show goes on even with an empty audience - no queue check here.
        serveCycle(getMaxVisitorsPerCycle());
    }

    /**
     * Returns a readable description showing all current details.
     *
     * @return a string describing the show and its operator
     */
    @Override
    public String toString() {
        return super.toString() + " (live performance, no inspection needed)";
    }
}
