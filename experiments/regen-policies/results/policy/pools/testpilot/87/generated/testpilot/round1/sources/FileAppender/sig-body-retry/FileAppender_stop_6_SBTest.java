package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the behaviour of {@link FileAppender#stop()}.
 *
 * The test verifies two scenarios in a single @Test method:
 * <ul>
 *   <li>When the appender has not been started, {@code stop()} returns early and does not
 *       modify the filename‑collision map.</li>
 *   <li>When the appender is started, {@code stop()} invokes the superclass implementation,
 *       clears the started flag and removes the appender's entry from the filename‑collision map.</li>
 * </ul>
 */
public class FileAppender_stop_6_SBTest {

    @Test
    public void testStop() {
        // --------------------------------------------------------------------
        // Common test fixtures: a Context and the filename‑collision map
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        Map<String, String> collisionMap = new HashMap<>();
        // Use the literal key that Logback expects for the collision map.
        context.putObject("FILENAME_COLLISION_MAP", collisionMap);

        // --------------------------------------------------------------------
        // 1. Appender that has NOT been started – stop() should be a no‑op
        // --------------------------------------------------------------------
        FileAppender<Object> notStartedAppender = new FileAppender<Object>() {
            @Override
            public void start() {
                // Bypass real start logic – just mark as started if ever called
                this.started = true;
            }
        };
        notStartedAppender.setContext(context);
        notStartedAppender.setName("notStartedAppender");
        collisionMap.put("notStartedAppender", "dummy.log");

        // Verify pre‑condition
        assertFalse(notStartedAppender.isStarted());
        assertTrue(collisionMap.containsKey("notStartedAppender"));

        // Invoke stop() – should return early
        notStartedAppender.stop();

        // The map must remain unchanged and the appender must still be not started
        assertFalse(notStartedAppender.isStarted());
        assertTrue(collisionMap.containsKey("notStartedAppender"));

        // --------------------------------------------------------------------
        // 2. Appender that IS started – stop() should clear the map entry
        // --------------------------------------------------------------------
        FileAppender<Object> startedAppender = new FileAppender<Object>() {
            @Override
            public void start() {
                // Directly set the protected 'started' flag to true
                this.started = true;
            }
        };
        startedAppender.setContext(context);
        startedAppender.setName("startedAppender");
        collisionMap.put("startedAppender", "real.log");

        // Ensure the entry is present before start/stop
        assertTrue(collisionMap.containsKey("startedAppender"));

        // Start the appender (our overridden start just flips the flag)
        startedAppender.start();
        assertTrue(startedAppender.isStarted());

        // Now stop – this should invoke super.stop() and remove the map entry
        startedAppender.stop();

        // After stop the appender must be marked as not started
        assertFalse(startedAppender.isStarted());

        // The collision map must no longer contain the appender's name
        assertFalse(collisionMap.containsKey("startedAppender"));
    }
}
