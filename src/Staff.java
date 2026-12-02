/**
 * Staff represents an employee of the theme park.
 *
 * <p>Staff members operate attractions (rides and shows) and perform safety
 * inspections on anything {@link Inspectable}. This class demonstrates the
 * Module 3 concepts of encapsulation (private fields with controlled access),
 * multiple constructors (a sensible default role when none is given) and a
 * readable toString representation.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class Staff {

    /** Unique numeric identifier of this employee. */
    private int id;

    /** Full name of this employee. */
    private String name;

    /** Age of this employee in years. */
    private int age;

    /** Job role of this employee (e.g. "Attendant", "Technician"). */
    private String role;

    /**
     * Creates a fully described staff member.
     *
     * @param id   unique numeric identifier (digits only)
     * @param name full name of the employee
     * @param age  age of the employee in years
     * @param role job role of the employee
     */
    public Staff(int id, String name, int age, String role) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role;
    }

    /**
     * Creates a staff member with the default role "Attendant".
     * This is an example of offering more than one way to construct an object
     * when the caller does not have every piece of information.
     *
     * @param id   unique numeric identifier (digits only)
     * @param name full name of the employee
     * @param age  age of the employee in years
     */
    public Staff(int id, String name, int age) {
        // Delegate to the main constructor with a sensible default role.
        this(id, name, age, "Attendant");
    }

    /**
     * Gets the unique identifier of this employee.
     * @return the staff id
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the name of this employee.
     * @return the staff name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the age of this employee.
     * @return the staff age
     */
    public int getAge() {
        return age;
    }

    /**
     * Gets the job role of this employee.
     * @return the staff role
     */
    public String getRole() {
        return role;
    }

    /**
     * Performs a safety inspection on any object that implements Inspectable.
     *
     * <p>Because the parameter type is the Inspectable interface, this single
     * method works for rides, toilets and any future inspectable facility
     * (car park, first aid station), even though those classes share no common
     * ancestor apart from the interface.</p>
     *
     * @param target      the object to inspect (must implement Inspectable)
     * @param resultNotes a short description of the inspection outcome
     */
    public void performInspection(Inspectable target, String resultNotes) {
        System.out.println("[INSPECTION] " + name + " (Staff #" + id
                + ") is inspecting " + target.getDescription() + "...");

        // Close the object for the duration of the inspection,
        // record the result, then reopen it for normal use.
        target.closeForInspection();
        System.out.println("[INSPECTION] " + target.getDescription()
                + " is now CLOSED for inspection. Open? " + target.isOpen());

        target.recordInspectionResult(resultNotes);

        target.reopenAfterInspection();
        System.out.println("[INSPECTION] " + target.getDescription()
                + " has been reopened. Open? " + target.isOpen());
    }

    /**
     * Returns a readable description of this staff member showing all details.
     *
     * @return a string such as "Staff #1: Alice, age 30, role Attendant"
     */
    @Override
    public String toString() {
        return "Staff #" + id + ": " + name + ", age " + age + ", role " + role;
    }
}
