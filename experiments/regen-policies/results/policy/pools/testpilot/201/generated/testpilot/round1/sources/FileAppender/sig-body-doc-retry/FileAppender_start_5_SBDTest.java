package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@link FileAppender#start()} method.
 */
public class FileAppender_start_5_SBDTest {

    /**
     * A thin test double that records calls to the protected methods used by {@code start()}.
     */
    private static class TestFileAppender<E> extends FileAppender<E> {

        boolean openFileCalled = false;
        List<String> errorMessages = new ArrayList<>();

        TestFileAppender() {
            // give the appender a context so that internal logging works
            // ContextUtil.getContext() takes no arguments in recent Logback versions
            setContext(ContextUtil.getContext());
        }

        @Override
        public void openFile(String filename) throws IOException {
            // avoid real I/O – just record that the method was invoked
            openFileCalled = true;
        }

        @Override
        protected boolean checkForFileCollisionInPreviousFileAppenders() {
            // for this test we assume there is no collision
            return false;
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }
    }

    @Test
    public void testStart() throws Exception {
        // create a temporary file name (the file itself is never created)
        File tmp = File.createTempFile("logback-test", ".log");
        tmp.delete(); // we only need the name, not the actual file

        TestFileAppender<Object> appender = new TestFileAppender<>();
        appender.setFile(tmp.getAbsolutePath()); // set the required "File" property
        appender.setAppend(false);               // default value, not prudent mode
        appender.setPrudent(false);              // ensure prudent mode is off

        // invoke the method under test
        appender.start();

        // verify that openFile was called and no errors were recorded
        assertTrue("openFile should have been called", appender.openFileCalled);
        assertTrue("No error messages should have been added", appender.errorMessages.isEmpty());

        // verify that the appender is marked as started (super.start() was executed)
        assertTrue("Appender should be started", appender.isStarted());
    }
}
