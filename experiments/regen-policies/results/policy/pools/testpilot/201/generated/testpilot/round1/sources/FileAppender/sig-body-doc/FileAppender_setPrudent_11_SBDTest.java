package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SBDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // ----- verify getter / setter behaviour -----
        FileAppender<Object> appender = new FileAppender<>();
        assertFalse("Prudent should be false by default", appender.isPrudent());

        appender.setPrudent(true);
        assertTrue("Prudent should be true after setting to true", appender.isPrudent());

        appender.setPrudent(false);
        assertFalse("Prudent should be false after setting to false", appender.isPrudent());

        // ----- verify that prudent mode influences the output stream type -----
        // create a temporary file for the appender to write to
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // configure the appender for prudent mode
        FileAppender<Object> prudentAppender = new FileAppender<>();
        prudentAppender.setContext(new ContextBase());
        prudentAppender.setFile(tempFile.getAbsolutePath());
        prudentAppender.setPrudent(true);
        prudentAppender.start();

        assertTrue("Appender should have started", prudentAppender.isStarted());

        // use reflection to obtain the protected 'outputStream' field from OutputStreamAppender
        Field outputStreamField = prudentAppender.getClass()
                                                .getSuperclass()
                                                .getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(prudentAppender);

        assertThat("In prudent mode the output stream must be a ResilientFileOutputStream",
                   outputStream, Matchers.instanceOf(ResilientFileOutputStream.class));

        prudentAppender.stop();

        // configure the appender for non‑prudent mode and verify a different stream type
        FileAppender<Object> nonPrudentAppender = new FileAppender<>();
        nonPrudentAppender.setContext(new ContextBase());
        nonPrudentAppender.setFile(tempFile.getAbsolutePath());
        nonPrudentAppender.setPrudent(false);
        nonPrudentAppender.start();

        assertTrue("Appender should have started", nonPrudentAppender.isStarted());

        Field nonPrudentStreamField = nonPrudentAppender.getClass()
                                                       .getSuperclass()
                                                       .getDeclaredField("outputStream");
        nonPrudentStreamField.setAccessible(true);
        Object nonPrudentStream = nonPrudentStreamField.get(nonPrudentAppender);

        assertThat("In non‑prudent mode the output stream must NOT be a ResilientFileOutputStream",
                   nonPrudentStream, Matchers.not(Matchers.instanceOf(ResilientFileOutputStream.class)));

        nonPrudentAppender.stop();
    }
}
