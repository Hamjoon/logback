package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Unit test for {@link FileAppender#start()}.
 *
 * The test creates a temporary file, configures a minimal {@link FileAppender},
 * supplies a dummy encoder and verifies that:
 * <ul>
 *   <li>The appender reports being started.</li>
 *   <li>The underlying output stream is a {@link ResilientFileOutputStream}.</li>
 *   <li>The target file exists after start.</li>
 * </ul>
 */
public class FileAppender_start_5_STest {

    /**
     * Minimal encoder that does nothing – sufficient for the {@code start()}
     * logic of {@link FileAppender}.
     */
    private static class DummyEncoder extends EncoderBase<Object> {
        @Override
        public void doEncode(Object event) {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }

        @Override
        public void init(OutputStream os) {
            // no‑op
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file that will be used by the appender.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        // Ensure the file is removed after the JVM exits.
        tempFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Configure the FileAppender with the required minimal settings.
        // -----------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());          // required context
        appender.setFile(tempFile.getAbsolutePath());     // target file
        appender.setAppend(false);                       // overwrite mode
        appender.setEncoder(new DummyEncoder());         // dummy encoder

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // 4. Verify that the appender reports being started.
        // -----------------------------------------------------------------
        assertTrue("Appender should be started after start()", appender.isStarted());

        // -----------------------------------------------------------------
        // 5. Verify that the underlying output stream is a
        //    ResilientFileOutputStream (the concrete class used by FileAppender).
        // -----------------------------------------------------------------
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(appender);
        assertNotNull("OutputStream should have been created", outputStream);
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                outputStream instanceof ResilientFileOutputStream);

        // -----------------------------------------------------------------
        // 6. Verify that the target file now exists on disk.
        // -----------------------------------------------------------------
        assertTrue("Target file must exist after start()", tempFile.exists());
    }
}
