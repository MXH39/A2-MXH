import java.util.concurrent.atomic.AtomicInteger;

/**
 * AttractionRunner is a Runnable task that makes ONE attraction run several
 * cycles in its own thread, updating a shared park-wide counter as it goes.
 *
 * <p>The shared counter is an AtomicInteger rather than a plain int. When
 * several threads execute "count++" on the same plain int at the same time,
 * the read-add-write steps can interleave and updates get lost - the classic
 * race condition. AtomicInteger performs the whole read-add-write atomically,
 * so no visitor is ever lost from the park-wide total, no matter how many
 * attractions update it simultaneously.</p>
 *
 * @author A2 student
 * @version 1.0
 */
public class AttractionRunner implements Runnable {

    /** The attraction this task operates. */
    private Attraction attraction;

    /** How many cycles this task should run. */
    private int cyclesToRun;

    /** The shared, thread-safe park-wide visitor total. */
    private AtomicInteger parkWideTotal;

    /**
     * Creates a runner task for one attraction.
     *
     * @param attraction    the attraction to run
     * @param cyclesToRun   how many cycles to run in this task
     * @param parkWideTotal the shared counter all runners update
     */
    public AttractionRunner(Attraction attraction, int cyclesToRun,
                            AtomicInteger parkWideTotal) {
        this.attraction = attraction;
        this.cyclesToRun = cyclesToRun;
        this.parkWideTotal = parkWideTotal;
    }

    /**
     * Runs the requested number of cycles, updating the shared park-wide
     * total with every visitor served. Because run() executes in its own
     * thread, the attraction's cycles happen in PARALLEL with the other
     * attractions instead of one after another.
     */
    @Override
    public void run() {
        System.out.println("[THREAD] " + Thread.currentThread().getName()
                + " starts running " + attraction.getDescription()
                + " for " + cyclesToRun + " cycle(s).");

        for (int i = 0; i < cyclesToRun; i++) {
            int before = attraction.getHistorySize();
            attraction.runCycle();
            // Every visitor newly recorded by this cycle adds to the
            // shared total. addAndGet() is atomic - thread safe.
            int servedNow = attraction.getHistorySize() - before;
            if (servedNow > 0) {
                parkWideTotal.addAndGet(servedNow);
            }
        }

        System.out.println("[THREAD] " + Thread.currentThread().getName()
                + " finished " + attraction.getDescription() + ".");
    }
}
