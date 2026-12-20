package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.spi.ContextBase;               // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prudent mode ON – the appender must force append=true and use
        //    ResilientFileOutputStream.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        FileAppender<Object> prudentAppender = new FileAppender<>();
        prudentAppender.setContext(new ContextBase());
        prudentAppender.setFile(tempFile.getAbsolutePath());
        prudentAppender.setPrudent(true);          // <-- method under test
        prudentAppender.start();

        // the flag is set
        assertTrue("Appender should report prudent mode enabled", prudentAppender.isPrudent());
        // prudent mode forces append=true regardless of previous value
        assertTrue("Appender must force append=true in prudent mode", prudentAppender.isAppend());
        // the underlying stream must be a ResilientFileOutputStream
        assertThat("Output stream should be ResilientFileOutputStream when prudent",
                prudentAppender.getOutputStream(),
                Matchers.instanceOf(ResilientFileOutputStream.class));

        prudentAppender.stop();

        // --------------------------------------------------------------------
        // 2. Prudent mode OFF – normal behaviour (no ResilientFileOutputStream,
        //    append flag respects what was set).
        // --------------------------------------------------------------------
        FileAppender<Object> normalAppender = new FileAppender<>();
        normalAppender.setContext(new ContextBase());
        normalAppender.setFile(tempFile.getAbsolutePath());
        normalAppender.setPrudent(false);          // <-- method under test
        normalAppender.setAppend(false);           // explicit non‑append
        normalAppender.start();

        assertFalse("Appender should report prudent mode disabled", normalAppender.isPrudent());
        assertFalse("Appender should respect append flag when not prudent", normalAppender.isAppend());
        assertThat("Output stream must NOT be ResilientFileOutputStream when not prudent",
                normalAppender.getOutputStream(),
                Matchers.not(Matchers.instanceOf(ResilientFileOutputStream.class)));

        normalAppender.stop();
    }
}
