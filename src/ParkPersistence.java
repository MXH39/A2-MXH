import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;

/**
 * ParkPersistence saves a Park to a text file and restores it, handling all
 * the ways file operations can fail without crashing the program.
 *
 * <p>File format (one record per line, fields separated by commas):</p>
 * <pre>
 *   STAFF,id,name,age,role
 *   VISITOR,id,name,age
 *   RIDE,id,name,maxPerCycle,operatorStaffId|-        ('-' = no operator)
 *   SHOW,id,name,maxPerCycle,operatorStaffId|-
 *   QUEUE,attractionId,visitorId;visitorId;...
 *   HISTORY,attractionId,visitorId;visitorId;...
 * </pre>
 *
 * <p>The RIDE/SHOW records carry the operator id and today's completed
 * cycle count as extra fields; visitor details are stored once per visitor
 * and referenced by id elsewhere, so nothing is duplicated.</p>
 *
 * <p>Error handling strategy: a missing file, an unreadable file or ONE
 * malformed line must never destroy the rest of the park. Missing/unreadable
 * files are reported and an empty park is returned; malformed lines are
 * reported, skipped, and loading continues with the remaining lines.
 * try-with-resources guarantees the file readers/writers are always closed,
 * whether the operation succeeds or fails.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class ParkPersistence {

    /**
     * Saves the whole state of the park (attractions, operators, waiting
     * queues and service histories) to the given file.
     *
     * @param park     the park to save
     * @param fileName the file to write to, e.g. "park_backup.txt"
     * @return true if the save succeeded, false if it failed
     */
    public static boolean savePark(Park park, String fileName) {
        // try-with-resources: the BufferedWriter is closed automatically,
        // even if an exception is thrown somewhere in this block.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            // Collect every staff member mentioned as an operator.
            LinkedHashSet<Staff> staffUsed = new LinkedHashSet<Staff>();
            for (Attraction a : park.getAttractions().values()) {
                if (a.hasOperator()) {
                    staffUsed.add(a.getOperator());
                }
            }
            for (Staff s : staffUsed) {
                writer.write("STAFF," + s.getId() + "," + s.getName() + ","
                        + s.getAge() + "," + s.getRole());
                writer.newLine();
            }

            // Collect every visitor that appears in any queue or history.
            // A LinkedHashSet keeps them unique (id equality) and in a
            // stable order.
            LinkedHashSet<Visitor> visitorsUsed = new LinkedHashSet<Visitor>();
            for (Attraction a : park.getAttractions().values()) {
                visitorsUsed.addAll(a.getWaitingQueue());
                visitorsUsed.addAll(a.getServiceHistory());
            }
            for (Visitor v : visitorsUsed) {
                writer.write("VISITOR," + v.getId() + "," + v.getName() + ","
                        + v.getAge());
                writer.newLine();
            }

            // One record per attraction, then its queue and history records.
            for (Attraction a : park.getAttractions().values()) {
                String type = (a instanceof Ride) ? "RIDE" : "SHOW";
                String operatorId = a.hasOperator()
                        ? String.valueOf(a.getOperator().getId()) : "-";

                // Join sub-lists with ';' so the comma stays the field
                // separator of the record.
                writer.write(type + "," + a.getId() + "," + a.getName() + ","
                        + a.getMaxVisitorsPerCycle() + "," + operatorId + ","
                        + a.getCycleCount());
                writer.newLine();

                writer.write("QUEUE," + a.getId() + ","
                        + joinIds(a.getWaitingQueue()));
                writer.newLine();

                writer.write("HISTORY," + a.getId() + ","
                        + joinIds(a.getServiceHistory()));
                writer.newLine();
            }

            System.out.println("[BACKUP] Saved " + park.getDescription()
                    + " to file '" + fileName + "' - backup succeeded.");
            return true;

        } catch (IOException e) {
            // The file could not be opened or written - report and continue.
            System.out.println("[BACKUP] FAILED to save park to '" + fileName
                    + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads a park back from a file, rebuilding all attractions, operators,
     * waiting queues and service histories. Designed to survive problems:
     * a missing or unreadable file yields an empty park, and one corrupted
     * line is skipped without losing the rest of the data.
     *
     * @param fileName the file to read from
     * @return the restored park (empty if the file is missing/unreadable)
     */
    public static Park loadPark(String fileName) {
        Park park = null;
        ArrayList<String> lines = new ArrayList<String>();

        // ---- Pass 1: read every line into memory (or fail gracefully) ----
        // try-with-resources again: the reader is always closed afterwards.
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            // Typical cause: the file does not exist or cannot be opened.
            System.out.println("[RESTORE] FAILED to read '" + fileName + "': "
                    + e.getMessage() + " - starting with an empty park.");
            return new Park("Recovered Park");
        }

        // ---- Pass 2: rebuild the objects from the stored records ----
        HashMap<Integer, Staff> staffById = new HashMap<Integer, Staff>();
        HashMap<Integer, Visitor> visitorById = new HashMap<Integer, Visitor>();
        int badLines = 0;

        for (String line : lines) {
            String[] fields = line.split(",");
            try {
                String type = fields[0].trim();
                if (type.equals("STAFF")) {
                    // STAFF,id,name,age,role
                    Staff s = new Staff(Integer.parseInt(fields[1]), fields[2],
                            Integer.parseInt(fields[3]), fields[4]);
                    staffById.put(s.getId(), s);
                } else if (type.equals("VISITOR")) {
                    // VISITOR,id,name,age
                    Visitor v = new Visitor(Integer.parseInt(fields[1]), fields[2],
                            Integer.parseInt(fields[3]));
                    visitorById.put(v.getId(), v);
                } else if (type.equals("RIDE") || type.equals("SHOW")) {
                    // RIDE|SHOW,id,name,maxPerCycle,operatorId|-
                    Attraction a;
                    if (type.equals("RIDE")) {
                        a = new Ride(fields[1], fields[2], Integer.parseInt(fields[3]));
                    } else {
                        a = new Show(fields[1], fields[2], Integer.parseInt(fields[3]));
                    }
                    if (park == null) {
                        park = new Park("Recovered Park");
                    }
                    park.registerAttraction(a);

                    // Restore the operator if the record stores one.
                    if (!fields[4].trim().equals("-")) {
                        Staff operator = staffById.get(Integer.parseInt(fields[4].trim()));
                        if (operator != null) {
                            a.restoreOperator(operator);
                        }
                    }

                    // Restore today's cycle count when the record has it.
                    if (fields.length > 5) {
                        a.setCycleCount(Integer.parseInt(fields[5].trim()));
                    }
                } else if (type.equals("QUEUE") || type.equals("HISTORY")) {
                    // QUEUE|HISTORY,attractionId,visitorId;visitorId;...
                    if (park == null) {
                        throw new IllegalStateException("no attractions loaded yet");
                    }
                    Attraction a = park.findAttraction(fields[1].trim());
                    if (a == null) {
                        throw new IllegalStateException(
                                "record refers to unknown attraction " + fields[1]);
                    }
                    if (fields.length > 2 && !fields[2].trim().isEmpty()) {
                        for (String visitorId : fields[2].split(";")) {
                            Visitor v = visitorById.get(Integer.parseInt(visitorId.trim()));
                            if (v == null) {
                                throw new IllegalStateException(
                                        "record refers to unknown visitor " + visitorId);
                            }
                            if (type.equals("QUEUE")) {
                                a.addVisitorToQueue(v);
                            } else {
                                a.addVisitorToHistory(v);
                            }
                        }
                    }
                } else {
                    // Unknown record type - treat as a corrupted line.
                    throw new IllegalStateException("unknown record type '" + type + "'");
                }
            } catch (Exception e) {
                // One bad line must not destroy the rest of the park:
                // report it, skip it, keep going.
                badLines++;
                System.out.println("[RESTORE] WARNING: skipped corrupted line "
                        + badLines + " ('" + line + "'): " + e.getMessage());
            }
        }

        if (park == null) {
            park = new Park("Recovered Park");
        }

        // The park name itself is not stored in the simple record format;
        // report clearly what has been restored.
        System.out.println("[RESTORE] Loaded '" + fileName + "': "
                + park.getAttractions().size() + " attraction(s) restored, "
                + badLines + " corrupted line(s) skipped.");
        return park;
    }

    /**
     * Joins the ids of a list of visitors into one string such as
     * "101;102;103" for storage inside a single record field.
     *
     * @param visitors the visitors whose ids should be joined
     * @return the joined id string, or an empty string if the list is empty
     */
    private static String joinIds(java.util.List<Visitor> visitors) {
        StringBuilder sb = new StringBuilder();
        for (Visitor v : visitors) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(v.getId());
        }
        return sb.toString();
    }
}
