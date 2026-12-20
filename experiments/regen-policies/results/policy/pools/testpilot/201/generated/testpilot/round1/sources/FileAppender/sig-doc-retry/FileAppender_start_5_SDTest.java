package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.util.List;

/**
 * Tests for {@link FileAppender#start()}.
 */
public class FileAppender_start_5_SDTest {

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1. When a file name is supplied the appender should start
        //    and create an output stream that points to the file.
        // -------------------------------------------------
        File tempFile = File.createTempFile("logback-test-", ".log");
        // ensure the file is removed after the test
        tempFile.deleteOnExit();

        // obtain a Context instance via ContextUtil (instance method)
        ContextUtil contextUtil = new ContextUtil();

        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(contextUtil.getContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(true);               // any value, just to exercise the code path
        appender.start();

        // the appender must be started
        assertTrue("Appender should be started when file is set", appender.isStarted());
        // an output stream must have been created
        assertNotNull("OutputStream must not be null after start()", appender.getOutputStream());
        // the underlying file must exist (it is created by the output stream)
        assertTrue("Log file should exist after start()", tempFile.exists());

        // clean up
        appender.stop();

        // -------------------------------------------------
        // 2. When no file name is supplied the appender must NOT start
        //    and must record an error status.
        // -------------------------------------------------
        FileAppender<Object> appenderNoFile = new FileAppender<>();
        appenderNoFile.setContext(contextUtil.getContext());
        // deliberately do NOT call setFile(...)
        appenderNoFile.start();

        // the appender must not be started
        assertFalse("Appender should NOT be started when file is not set", appenderNoFile.isStarted());

        // an error status containing the expected message must be present
        List<Status> statusList = appenderNoFile.getStatusManager().getCopyOfStatusList();
        assertThat("Status list should contain an error about missing file",
                statusList,
                Matchers.hasItem(
                        Matchers.hasProperty("message",
                                Matchers.containsString("File property not set"))));

        // clean up
        appenderNoFile.stop();
    }
}
