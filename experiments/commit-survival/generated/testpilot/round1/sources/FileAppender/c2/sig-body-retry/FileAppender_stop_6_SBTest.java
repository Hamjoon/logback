package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.Map;

/**
 * Tests the {@link FileAppender#stop()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>If the appender is started, {@code stop()} removes the appender's name
 *       from the filename‑collision map stored in the context.</li>
 *   <li>The appender's {@code started} flag is cleared.</li>
 *   <li>If the appender is not started, {@code stop()} leaves the map untouched.</li>
 * </ul>
 */
public class FileAppender_stop_6_SBTest {

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a ContextBase and a filename‑collision map.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        // Obtain the collision map that Logback expects to be stored in the context.
        Map<String, String> collisionMap = ContextUtil.getFilenameCollisionMap(context);
        // Ensure the map is empty before we start.
        collisionMap.clear();

        // ------------------------------------------------------------
        // 2. Create a FileAppender, configure it and start it.
        // ------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("myTestAppender");

        // Use a temporary file to avoid side‑effects on the real file system.
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit(); // ensure cleanup
        appender.setFile(tempFile.getAbsolutePath());

        // Start the appender – this will open the file and set the started flag.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ------------------------------------------------------------
        // 3. Populate the collision map with an entry for this appender.
        // ------------------------------------------------------------
        collisionMap.put(appender.getName(), "dummyValue");
        assertTrue("Map must contain the appender name before stop()", collisionMap.containsKey(appender.getName()));

        // ------------------------------------------------------------
        // 4. Invoke stop() and verify the expected side‑effects.
        // ------------------------------------------------------------
        appender.stop();

        // The appender must no longer be started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The entry for this appender must have been removed from the map.
        assertFalse("Collision map must not contain the appender name after stop()", collisionMap.containsKey(appender.getName()));

        // ------------------------------------------------------------
        // 5. Call stop() again when the appender is already stopped.
        //    The map should stay unchanged (still empty for this key).
        // ------------------------------------------------------------
        // Re‑add the key to verify that a second stop does not re‑add it.
        collisionMap.put(appender.getName(), "anotherValue");
        appender.stop(); // second call – appender is not started, should return early.
        assertTrue("Collision map must still contain the key after a second stop on a non‑started appender",
                collisionMap.containsKey(appender.getName()));
    }
}
