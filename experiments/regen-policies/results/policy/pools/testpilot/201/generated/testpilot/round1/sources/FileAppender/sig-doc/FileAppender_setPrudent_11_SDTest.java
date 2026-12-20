package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // -----------------------------------------------------------------
        // 1) prudent = true  →  ResilientFileOutputStream must be used
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.start();

        try {
            assertTrue("Appender should be started", appender.isStarted());

            // obtain the private 'outputStream' field from OutputStreamAppender
            Field osField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
            osField.setAccessible(true);
            Object os = osField.get(appender);

            assertNotNull("outputStream must not be null", os);
            assertTrue("When prudent=true, outputStream must be a ResilientFileOutputStream",
                    os instanceof ResilientFileOutputStream);
        } finally {
            appender.stop();
            tempFile.delete();
        }

        // -----------------------------------------------------------------
        // 2) prudent = false →  a plain FileOutputStream (or Buffered) must be used
        // -----------------------------------------------------------------
        tempFile = File.createTempFile("logback-test", ".log");
        appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(false);
        appender.start();

        try {
            assertTrue("Appender should be started", appender.isStarted());

            Field osField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
            osField.setAccessible(true);
            Object os = osField.get(appender);

            assertNotNull("outputStream must not be null", os);
            assertFalse("When prudent=false, outputStream must NOT be a ResilientFileOutputStream",
                    os instanceof ResilientFileOutputStream);
        } finally {
            appender.stop();
            tempFile.delete();
        }
    }
}
