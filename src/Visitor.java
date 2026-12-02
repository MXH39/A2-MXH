import java.util.Objects;

/**
 * Visitor represents a guest of the theme park.
 *
 * <p>Visitors can be ordered by age (this class implements
 * {@link Comparable}&lt;Visitor&gt;), and two visitors are considered the same
 * person when their IDs match (equals/hashCode are based on the ID only).
 * The ID-based identity is what later lets HashSet/HashMap detect that the
 * same guest has been counted before.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class Visitor implements Comparable<Visitor> {

    /** Unique identifier consisting of digits only. */
    private int id;

    /** Full name of this visitor. */
    private String name;

    /** Age of this visitor in years. */
    private int age;

    /**
     * Creates a fully described visitor.
     *
     * @param id   unique numeric identifier (digits only)
     * @param name full name of the visitor
     * @param age  age of the visitor in years
     */
    public Visitor(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * Creates a visitor with a sensible default age of 18 when the caller
     * does not know the real age. This is the "multiple constructors" idea:
     * more than one convenient way to build the object.
     *
     * @param id   unique numeric identifier (digits only)
     * @param name full name of the visitor
     */
    public Visitor(int id, String name) {
        this(id, name, 18); // default age
    }

    /**
     * Gets the unique identifier of this visitor.
     * @return the visitor id
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the name of this visitor.
     * @return the visitor name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the age of this visitor.
     * @return the visitor age
     */
    public int getAge() {
        return age;
    }

    /**
     * Defines the natural ordering of visitors: ascending by age.
     *
     * <p>This is the key component reused in Part 4 when the service history
     * is displayed sorted by age.</p>
     *
     * @param other the visitor to compare against
     * @return a negative number if this visitor is younger, zero if the same
     *         age, positive if older
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /**
     * Two visitors are equal when they have the same ID. This means a visitor
     * served several times by an attraction, or counted by several attractions,
     * still represents one and the same person for set/map lookups.
     *
     * @param obj the object to compare with
     * @return true if obj is a Visitor with the same id
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) obj;
        return this.id == other.id;
    }

    /**
     * Hash code consistent with equals: based on the ID only, as required by
     * the contract of HashSet and HashMap.
     *
     * @return a hash code derived from the visitor id
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of this visitor showing all details,
     * so that System.out.println(visitor) shows everything at a glance.
     *
     * @return a string such as "Visitor #101: Bob, age 25"
     */
    @Override
    public String toString() {
        return "Visitor #" + id + ": " + name + ", age " + age;
    }
}
