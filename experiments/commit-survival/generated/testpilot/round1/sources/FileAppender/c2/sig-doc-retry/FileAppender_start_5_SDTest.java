package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextBase;               // <-- corrected import
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.OutputStreamAppender;          // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests the {@link FileAppender#start()} method.
 *
 * The test verifies that when a non‑null {@code file} property is supplied,
 * {@code start()} creates a {@link ResilientFileOutputStream}, marks the
 * appender as started and creates the underlying file on disk.
 */
public class FileAppender_start_5_SDTest {

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary file name (the file itself does not need to exist yet)
        File temp = File.createTempFile("logback-test-", ".log");
        // Delete it so that the appender will have to create it
        assertTrue("Unable to delete temporary file", temp.delete());

        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase()); // required for start()
        appender.setFile(temp.getAbsolutePath());
        appender.setAppend(false);
        // Use a tiny buffer size to keep the test fast
        appender.setBufferSize(FileSize.valueOf("1KB"));

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert --------------------------------------------------------
        // The appender should be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // The underlying output stream must be a ResilientFileOutputStream
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        Object os = outField.get(appender);
        assertNotNull("outputStream should not be null", os);
        assertTrue("outputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);

        // The file must now exist on the filesystem
        assertTrue("Log file should have been created", temp.isFile());

        // Clean up
        appender.stop();
        assertTrue("Failed to delete log file after test", temp.delete());
    }
}
