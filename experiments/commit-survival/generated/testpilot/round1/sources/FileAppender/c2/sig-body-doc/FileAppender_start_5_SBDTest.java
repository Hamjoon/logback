package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_start_5_SBDTest {

    /**
     * Tests the {@link FileAppender#start()} method.
     *
     * <p>Two scenarios are covered in a single test method:
     * <ul>
     *   <li>When a file name is supplied, {@code prudent} mode forces {@code append}
     *       to {@code true}, the file is opened and the appender is started.</li>
     *   <li>When no file name is supplied, the appender does not start and no
     *       attempt to open a file is made.</li>
     * </ul>
     */
    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // Scenario 1 – normal start with prudent mode enabled
        // -------------------------------------------------
        TestableFileAppender<Object> appender = new TestableFileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile("test.log");
        appender.setAppend(false);   // will be forced to true because prudent = true
        appender.setPrudent(true);

        appender.start();

        // the appender must be started
        assertTrue("Appender should be started", appender.isStarted());
        // prudent mode forces append to true
        assertTrue("Append should be forced to true in prudent mode", appender.isAppend());
        // openFile must have been invoked with the supplied file name
        assertTrue("openFile should have been called", appender.openCalled);
        assertEquals("test.log", appender.openedFile);

        // -------------------------------------------------
        // Scenario 2 – start without a file name
        // -------------------------------------------------
        TestableFileAppender<Object> appenderNoFile = new TestableFileAppender<>();
        appenderNoFile.setContext(new ContextBase());

        appenderNoFile.start();

        // the appender must NOT be started
        assertFalse("Appender should not be started when file is not set", appenderNoFile.isStarted());
        // openFile must NOT have been called
        assertFalse("openFile must not be called when file is missing", appenderNoFile.openCalled);
    }

    /**
     * A thin subclass of {@link FileAppender} that overrides {@code openFile}
     * so that no real I/O is performed. It records whether the method was
     * called and with which file name.
     */
    private static class TestableFileAppender<E> extends FileAppender<E> {
        String openedFile;
        boolean openCalled = false;

        @Override
        protected void openFile(String filename) throws java.io.IOException {
            this.openedFile = filename;
            this.openCalled = true;
            // Do not actually open any file – we only need to know that the method was invoked.
        }
    }
}
