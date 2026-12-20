package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Test for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_STest {

    @Test
    public void testSetFile() throws Exception {
        // Create the appender and give it a context (required for start/stop)
        RollingFileAppender<DeferredProcessingAware> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Initially no file is configured
        assertNull("File should be null before setFile()", appender.getFile());

        // Prepare a temporary file path – we delete it so the appender can create it
        Path tempFile = Files.createTempFile("logback-test", ".log");
        Files.deleteIfExists(tempFile);
        String filePath = tempFile.toString();

        // Set the file name
        appender.setFile(filePath);
        assertEquals("setFile should store the supplied path", filePath, appender.getFile());

        // Starting the appender should cause the file to be created
        appender.start();
        assertTrue("File should exist after appender.start()", Files.exists(Paths.get(filePath)));

        // Clean up
        appender.stop();
        Files.deleteIfExists(Paths.get(filePath));
    }
}
