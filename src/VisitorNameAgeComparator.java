import java.util.Comparator;

/**
 * VisitorNameAgeComparator defines an ordering of visitors that is completely
 * independent of the natural (age) ordering implemented in Visitor.
 *
 * <p>Visitors are first compared by name; when two visitors share the same
 * name, the tie is broken by age. This demonstrates the Comparator mechanism:
 * a second, external way of sorting the same objects without touching the
 * Visitor class itself.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class VisitorNameAgeComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name first, then by age as a tie-breaker.
     *
     * @param a the first visitor
     * @param b the second visitor
     * @return negative/zero/positive following the Comparator contract
     */
    @Override
    public int compare(Visitor a, Visitor b) {
        // Compare names alphabetically.
        int byName = a.getName().compareToIgnoreCase(b.getName());
        if (byName != 0) {
            return byName;
        }
        // Same name: the younger visitor comes first.
        return Integer.compare(a.getAge(), b.getAge());
    }
}
