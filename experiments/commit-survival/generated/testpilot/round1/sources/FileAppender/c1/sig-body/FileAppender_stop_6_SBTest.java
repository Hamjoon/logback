package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the behaviour of {@link FileAppender#stop()}.
 *
 * The method should:
 * <ul>
 *   <li>do nothing when the appender has not been started</li>
 *   <li>invoke {@code super.stop()} (which clears the started flag)</li>
 *   <li>remove the appender's name from the filename‑collision map stored in the context</li>
 * </ul>
 */
public class FileAppender_stop_6_SBTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Context with a filename‑collision map
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FILENAME_COLLISION_MAP, collisionMap);

        // -----------------------------------------------------------------
        // 2. Create and start a FileAppender (so that stop() will execute its
        //    main logic)
        // -----------------------------------------------------------------
        FileAppender<Object> startedAppender = new FileAppender<>();
        startedAppender.setContext(context);
        startedAppender.setName("startedAppender");

        // a temporary file is required for the appender to start successfully
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        startedAppender.setFile(tempFile.getAbsolutePath());

        startedAppender.start();               // triggers super.start()
        assertTrue("Appender should be started", startedAppender.isStarted());

        // simulate that the appender has been registered in the collision map
        collisionMap.put(startedAppender.getName(), "dummy");
        assertTrue("Collision map must contain the appender name before stop",
                collisionMap.containsKey(startedAppender.getName()));

        // -----------------------------------------------------------------
        // 3. Call stop() and verify the expected side‑effects
        // -----------------------------------------------------------------
        startedAppender.stop();

        // a) the started flag must be cleared (super.stop() was invoked)
        assertFalse("Appender must not be started after stop()", startedAppender.isStarted());

        // b) the entry must be removed from the collision map
        assertFalse("Collision map must no longer contain the appender name after stop()",
                collisionMap.containsKey(startedAppender.getName()));

        // -----------------------------------------------------------------
        // 4. Verify the early‑return path: stop() on a non‑started appender
        // -----------------------------------------------------------------
        // put a fresh entry into the map for the next appender
        collisionMap.put("nonStartedAppender", "dummy");

        FileAppender<Object> nonStartedAppender = new FileAppender<>();
        nonStartedAppender.setContext(context);
        nonStartedAppender.setName("nonStartedAppender");
        // No call to start() – the appender remains not started

        // Ensure the map still contains the entry before invoking stop()
        assertTrue("Collision map must contain the entry before invoking stop() on non‑started appender",
                collisionMap.containsKey("nonStartedAppender"));

        // Invoke stop(); it should return immediately and leave the map untouched
        nonStartedAppender.stop();

        // The map entry must still be present
        assertTrue("Collision map must remain unchanged when stop() is called on a non‑started appender",
                collisionMap.containsKey("nonStartedAppender"));
    }
}
