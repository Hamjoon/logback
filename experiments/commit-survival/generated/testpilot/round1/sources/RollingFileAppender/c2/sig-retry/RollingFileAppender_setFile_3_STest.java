package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_STest {

    @Test
    public void testSetFile() {
        // Create a RollingFileAppender instance (raw type is sufficient for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a Logback context – required for proper initialization.
        // ContextUtil#getContext() is an instance method in the version used by the test suite.
        ContextUtil contextUtil = new ContextUtil();
        appender.setContext(contextUtil.getContext());

        // Define a temporary file path inside the target directory (used by Maven/Gradle builds)
        String filePath = "target/rollingFileAppenderTest.log";
        File testFile = new File(filePath);
        // Ensure a clean state before the test runs
        if (testFile.exists()) {
            assertTrue("Unable to delete pre‑existing test file", testFile.delete());
        }

        // Invoke the method under test
        appender.setFile(filePath);

        // Verify that the internal file name was updated correctly
        assertEquals("The file name should be stored unchanged", filePath, appender.getFile());

        // The file should not be created yet – Logback opens the file lazily on the first append()
        assertFalse("File should not exist until the first logging event", testFile.exists());

        // Clean up the appender (stops any background threads, etc.)
        appender.stop();
    }
}
