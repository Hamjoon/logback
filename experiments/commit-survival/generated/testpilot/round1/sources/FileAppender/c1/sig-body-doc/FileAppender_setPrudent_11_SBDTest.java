package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests for {@link FileAppender#setPrudent(boolean)}.
 */
public class FileAppender_setPrudent_11_SBDTest {

    @Test
    public void testSetPrudent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify default (non‑prudent) behaviour
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        FileAppender<Object> nonPrudentAppender = new FileAppender<>();
        nonPrudentAppender.setContext(new ContextBase());
        nonPrudentAppender.setFile(tempFile.getAbsolutePath());
        nonPrudentAppender.setPrudent(false);   // explicit, but also the default
        nonPrudentAppender.start();

        // the flag must be false
        assertFalse("Appender should report non‑prudent mode", nonPrudentAppender.isPrudent());

        // output stream must NOT be a ResilientFileOutputStream
        assertNotNull("OutputStream must be initialised", nonPrudentAppender.getOutputStream());
        assertThat("Non‑prudent appender must not use ResilientFileOutputStream",
                nonPrudentAppender.getOutputStream(),
                Matchers.not(Matchers.instanceOf(ResilientFileOutputStream.class)));

        nonPrudentAppender.stop();

        // -----------------------------------------------------------------
        // 2. Verify prudent mode creates a ResilientFileOutputStream
        // -----------------------------------------------------------------
        FileAppender<Object> prudentAppender = new FileAppender<>();
        prudentAppender.setContext(new ContextBase());
        prudentAppender.setFile(tempFile.getAbsolutePath());
        prudentAppender.setPrudent(true);       // enable prudent mode
        prudentAppender.start();

        // the flag must be true
        assertTrue("Appender should report prudent mode", prudentAppender.isPrudent());

        // output stream must be a ResilientFileOutputStream
        assertNotNull("OutputStream must be initialised", prudentAppender.getOutputStream());
        assertThat("Prudent appender must use ResilientFileOutputStream",
                prudentAppender.getOutputStream(),
                Matchers.instanceOf(ResilientFileOutputStream.class));

        prudentAppender.stop();
    }
}
