package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_STest {

    @Test
    public void testStart() throws Exception {
        // create a temporary file path (the file itself does not need to exist yet)
        Path tempDir = Files.createTempDirectory("logback-test");
        File tempFile = new File(tempDir.toFile(), "test.log");

        // build the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);
        appender.setImmediateFlush(true);

        // mock a minimal Encoder – the appender only checks that it is present and started
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // Encoder.init expects an OutputStream, so we match any OutputStream instance
        Mockito.doNothing().when(encoder).init(Mockito.any(OutputStream.class));
        Mockito.doNothing().when(encoder).start();
        Mockito.when(encoder.isStarted()).thenReturn(true);
        appender.setEncoder(encoder);

        // invoke start()
        appender.start();

        // ---- assertions -------------------------------------------------------
        // the appender should be started
        assertTrue("Appender should be started", appender.isStarted());

        // an output stream must have been created and be of the expected type
        assertNotNull("OutputStream should not be null after start()", appender.getOutputStream());
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // the underlying file must now exist
        assertTrue("Log file should have been created", tempFile.exists());

        // clean‑up
        appender.stop();
        // delete the file and temporary directory
        tempFile.delete();
        tempDir.toFile().delete();
    }
}
