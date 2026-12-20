package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getFile()}.
 */
public class RollingFileAppender_getFile_4_STest {

    @Test
    public void testGetFile() {
        // Create a RollingFileAppender instance for a generic type (Object is sufficient for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a Logback context – the default context works fine for unit tests
        appender.setContext(ContextUtil.getContext());

        // Initially, no file has been set; getFile() should return null
        assertNull("File should be null before it is set", appender.getFile());

        // Define a file name and configure the appender
        String expectedFile = "target/test-output/rolling-file-appender.log";
        appender.setFile(expectedFile);

        // Starting the appender will cause it to open the file; this is required before getFile()
        // works reliably in the real implementation.
        appender.start();

        // Verify that getFile() now returns the file name we set
        assertEquals("getFile() should return the file name that was set", expectedFile, appender.getFile());

        // Clean up
        appender.stop();
    }
}
