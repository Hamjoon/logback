package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RollingFileAppender_rollover_5_SBDTest {

    @Test
    public void testRollover() throws Exception {
        // Create a temporary file to satisfy the appender's file requirement.
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // Subclass RollingFileAppender to intercept the protected methods that are
        // visible in the current Logback version (attemptRollover and attemptOpenFile).
        class TestAppender extends RollingFileAppender<Object> {
            final List<String> callSequence = new ArrayList<>();

            @Override
            protected void attemptRollover() {
                callSequence.add("attemptRollover");
                // No real rollover is performed.
            }

            @Override
            protected void attemptOpenFile() {
                callSequence.add("attemptOpenFile");
                // No real file handling is performed.
            }
        }

        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // Starting the appender is safe – the overridden methods prevent any real I/O.
        appender.start();

        // Invoke the method under test.
        appender.rollover();

        // Verify that the two intercepted protected methods were called in the correct order.
        List<String> seq = appender.callSequence;
        assertEquals("Exactly two internal steps should be executed", 2, seq.size());
        assertEquals("attemptRollover", seq.get(0));
        assertEquals("attemptOpenFile", seq.get(1));
    }
}
