package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#getFile()}.
 */
public class RollingFileAppender_getFile_4_STest {

    @Test
    public void testGetFile() {
        // Create a RollingFileAppender instance (raw type is sufficient for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Before any configuration the file name should be null
        assertNull("File name should be null before configuration", appender.getFile());

        // Provide a Logback context – required before starting the appender
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Define a temporary file name (no actual I/O is performed by getFile())
        String expectedFile = "target/testGetFile.log";
        appender.setFile(expectedFile);

        // Start the appender to initialise internal state
        appender.start();

        // Verify that getFile() returns the name that was set
        assertEquals("getFile() should return the configured file name", expectedFile, appender.getFile());

        // Clean up
        appender.stop();
    }
}
