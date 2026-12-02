import java.util.HashMap;
import java.util.HashSet;

/**
 * Park manages the whole collection of attractions and park-wide statistics.
 *
 * <p>Two different collections are used here, each chosen for its job:</p>
 * <ul>
 *   <li>{@code HashMap<String, Attraction>} maps each attraction id to its
 *       object, so any attraction can be retrieved in ONE step (O(1) lookup
 *       by key) instead of searching through a list every time.</li>
 *   <li>{@code HashSet<Visitor>} collects every visitor the park has served
 *       across all attractions; a set holds no duplicates, and because
 *       Visitor.equals/hashCode are id-based, the same guest counted many
 *       times still appears only once - exactly the "distinct visitors"
 *       statistic management wants.</li>
 * </ul>
 *
 * @author A2 student
 * @version 1.0
 */
public class Park {

    /** The name of this park. */
    private String name;

    /** All attractions, indexed by their unique id for fast retrieval. */
    private HashMap<String, Attraction> attractions;

    /**
     * Creates an empty park.
     *
     * @param name the name of the park
     */
    public Park(String name) {
        this.name = name;
        this.attractions = new HashMap<String, Attraction>();
    }

    /**
     * Registers an attraction so the park manages it. Registration fails
     * politely (with a message) if the id is already taken, since ids must
     * stay unique for lookup to be meaningful.
     *
     * @param attraction the attraction to add
     */
    public void registerAttraction(Attraction attraction) {
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[PARK] " + getDescription() + ": id "
                    + attraction.getId() + " is already registered - not added again.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[PARK] " + getDescription() + ": registered "
                + attraction.getDescription() + " under id " + attraction.getId());
    }

    /**
     * Retrieves an attraction directly by its unique id. Thanks to the
     * HashMap this is a single-step lookup, not a linear search.
     *
     * @param id the attraction id, e.g. "R1"
     * @return the attraction with that id, or null if not registered
     */
    public Attraction findAttraction(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("[PARK] " + getDescription()
                    + ": no attraction found with id " + id);
        } else {
            System.out.println("[PARK] " + getDescription() + ": lookup of id "
                    + id + " found " + found.getDescription());
        }
        return found;
    }

    /**
     * Reports how many "seats" each attraction has served so far.
     * The same visitor served several times by one attraction counts as
     * several seats, which is why each history size is reported as-is.
     */
    public void reportVisitorsPerAttraction() {
        System.out.println("[PARK] " + getDescription()
                + " - seats served per attraction:");
        // A for-each over the HashMap values visits every registered attraction.
        for (Attraction a : attractions.values()) {
            System.out.println("  " + a.getDescription() + ": "
                    + a.getHistorySize() + " seat(s), "
                    + a.getCycleCount() + " cycle(s) completed");
        }
    }

    /**
     * Reports the total number of DISTINCT visitors served anywhere in the
     * park today. The same guest who enjoyed several attractions is still
     * one person - the HashSet removes those duplicates automatically
     * because Visitor equality is defined by id.
     *
     * @return the number of different visitors served park-wide
     */
    public int countTotalDistinctVisitors() {
        HashSet<Visitor> distinctVisitors = new HashSet<Visitor>();
        // Gather every visitor from every attraction's history into one set.
        for (Attraction a : attractions.values()) {
            distinctVisitors.addAll(a.getServiceHistory());
        }
        System.out.println("[PARK] " + getDescription() + " served "
                + distinctVisitors.size() + " distinct visitor(s) today.");
        return distinctVisitors.size();
    }

    /**
     * Gets (read-only use) the map of registered attractions.
     *
     * @return the attractions keyed by id
     */
    public HashMap<String, Attraction> getAttractions() {
        return attractions;
    }

    /**
     * Returns a readable description of the park.
     *
     * @return a string such as "Park 'Sunshine World' (2 attractions)"
     */
    public String getDescription() {
        return "Park '" + name + "' (" + attractions.size() + " attractions)";
    }

    /**
     * Returns a readable description showing all registered attractions.
     *
     * @return a multi-line string listing the park and its attractions
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(getDescription() + ":");
        for (Attraction a : attractions.values()) {
            sb.append("\n  - ").append(a);
        }
        return sb.toString();
    }
}
