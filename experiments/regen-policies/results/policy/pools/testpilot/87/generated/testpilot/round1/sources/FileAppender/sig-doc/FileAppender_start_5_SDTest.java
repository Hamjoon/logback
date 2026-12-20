package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_SDTest {

    @Test
    public void testStart() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary file that will be used by the appender
        File temp = File.createTempFile("logback-test-", ".log");
        temp.deleteOnExit();

        // configure a real FileAppender instance
        FileAppender<Object> realAppender = new FileAppender<>();
        realAppender.setContext(new ContextBase());
        realAppender.setFile(temp.getAbsolutePath());
        realAppender.setAppend(false); // we want to verify the flag is passed correctly

        // spy on the real instance so we can verify protected method calls
        @SuppressWarnings("unchecked")
        FileAppender<Object> appender = (FileAppender<Object>) Mockito.spy(realAppender);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // verify that the protected openFile method was invoked with the expected arguments
        Mockito.verify(appender).openFile(temp.getAbsolutePath(), false);

        // the appender should now be started
        assertTrue("Appender should be started", appender.isStarted());

        // the output stream created by start() must be a ResilientFileOutputStream
        assertNotNull("OutputStream should not be null after start()", appender.getOutputStream());
        assertThat(appender.getOutputStream(), Matchers.instanceOf(ResilientFileOutputStream.class));

        // the file name stored in the appender must match the one we set
        assertEquals("File name should be stored correctly", temp.getAbsolutePath(), appender.getFile());
    }
}
