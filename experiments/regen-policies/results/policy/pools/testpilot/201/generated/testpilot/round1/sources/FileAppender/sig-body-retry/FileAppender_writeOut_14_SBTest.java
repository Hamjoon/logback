package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.After;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class FileAppender_writeOut_14_SBTest {

    /**
     * Test subclass that records whether the {@code super.writeOut(event)} method
     * (i.e. the non‑prudent implementation) is invoked.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        boolean superWriteOutInvoked = false;

        @Override
        protected void writeOut(Object event) {
            // This method is the one defined in {@link OutputStreamAppender}.
            // It will be called by {@link FileAppender#writeOut(Object)} only when
            // prudent mode is disabled.
            superWriteOutInvoked = true;
            super.writeOut(event);
        }
    }

    private static final String TEST_FILE = "target/fileAppender_writeOut_14_SBTest.log";

    @After
    public void cleanUp() {
        // Delete the temporary file created during the test (if any)
        File f = new File(TEST_FILE);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    @Test
    public void testWriteOutPrudentCallsSafeWriteOut() throws Exception {
        // Arrange – create the test appender and configure it for prudent mode
        TestFileAppender appender = new TestFileAppender();
        appender.setFile(TEST_FILE);
        appender.setPrudent(true);          // enable prudent mode
        appender.start();                    // initialise the underlying output stream

        // Act – invoke the method under test
        Object dummyEvent = new Object();
        appender.writeOut(dummyEvent);

        // Assert – in prudent mode the private safeWriteOut(E) should be used,
        // therefore the overridden super.writeOut(E) must NOT have been called.
        assertFalse("super.writeOut(event) should not be invoked in prudent mode",
                appender.superWriteOutInvoked);
    }

    @Test
    public void testWriteOutNonPrudentCallsSuperWriteOut() throws Exception {
        // Arrange – same as above but with prudent mode disabled
        TestFileAppender appender = new TestFileAppender();
        appender.setFile(TEST_FILE);
        appender.setPrudent(false);         // disable prudent mode
        appender.start();

        // Act
        Object dummyEvent = new Object();
        appender.writeOut(dummyEvent);

        // Assert – without prudent mode the implementation should delegate to
        // the protected super.writeOut(event) method.
        assertTrue("super.writeOut(event) should be invoked when prudent mode is off",
                appender.superWriteOutInvoked);
    }
}
