package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link FileAppender#stop()} method.
 */
public class FileAppender_stop_6_SBTest {

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a real Context and install a filename‑collision map.
        ContextBase context = new ContextBase();
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FILENAME_COLLISION_MAP, collisionMap);

        // Create a temporary file for the appender (no real logging needed).
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // Configure the FileAppender.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("myAppender");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false); // simple configuration

        // Populate the collision map with an entry that matches the appender name.
        collisionMap.put("myAppender", "dummyValue");
        assertTrue("pre‑condition: map must contain the entry", collisionMap.containsKey("myAppender"));

        // Start the appender – this will also invoke the superclass start logic.
        appender.start();
        assertTrue("appender must be started before stop()", appender.isStarted());

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert ---------------------------------------------------------
        // After stop the appender must no longer be started.
        assertFalse("appender should be stopped", appender.isStarted());

        // The entry associated with the appender name must have been removed
        // from the filename‑collision map.
        assertFalse("collision map must no longer contain the appender name",
                collisionMap.containsKey("myAppender"));
    }
}
