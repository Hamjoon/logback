package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.OutputStream;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // ---------- Prudent = true ----------
        FileAppender<Object> prudentAppender = new FileAppender<>();
        prudentAppender.setContext(new ContextBase());

        File prudentFile = File.createTempFile("prudent-test", ".log");
        prudentFile.deleteOnExit();

        prudentAppender.setFile(prudentFile.getAbsolutePath());
        prudentAppender.setPrudent(true);          // the method under test
        prudentAppender.start();

        // verify internal state
        assertTrue("Appender should be in prudent mode", prudentAppender.isPrudent());
        assertFalse("Prudent mode forces append to be false", prudentAppender.isAppend());

        // verify the concrete output stream used
        OutputStream prudentOs = prudentAppender.getOutputStream();
        assertThat("Prudent mode must use ResilientFileOutputStream",
                prudentOs, Matchers.instanceOf(ResilientFileOutputStream.class));

        // clean up
        prudentAppender.stop();

        // ---------- Prudent = false ----------
        FileAppender<Object> normalAppender = new FileAppender<>();
        normalAppender.setContext(new ContextBase());

        File normalFile = File.createTempFile("normal-test", ".log");
        normalFile.deleteOnExit();

        normalAppender.setFile(normalFile.getAbsolutePath());
        normalAppender.setPrudent(false);         // explicit false
        normalAppender.setAppend(true);           // allow normal appending
        normalAppender.start();

        // verify internal state
        assertFalse("Appender should not be in prudent mode", normalAppender.isPrudent());
        assertTrue("Append flag should remain true when not prudent", normalAppender.isAppend());

        // verify the concrete output stream used
        OutputStream normalOs = normalAppender.getOutputStream();
        assertThat("Non‑prudent mode must NOT use ResilientFileOutputStream",
                normalOs, Matchers.not(Matchers.instanceOf(ResilientFileOutputStream.class)));

        // clean up
        normalAppender.stop();
    }
}
