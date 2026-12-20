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

        // Subclass RollingFileAppender to intercept the protected methods.
        class TestAppender extends RollingFileAppender<Object> {
            final List<String> callSequence = new ArrayList<>();

            @Override
            protected void closeOutputStream() {
                callSequence.add("closeOutputStream");
                // No real I/O is performed.
            }

            @Override
            protected void attemptRollover() {
                callSequence.add("attemptRollover");
            }

            @Override
            protected void attemptOpenFile() {
                callSequence.add("attemptOpenFile");
            }
        }

        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // Starting the appender is safe – it will try to open the file, but the
        // overridden methods prevent any real file handling.
        appender.start();

        // Invoke the method under test.
        appender.rollover();

        // Verify that the three protected methods were called in the correct order.
        List<String> seq = appender.callSequence;
        assertEquals("Exactly three internal steps should be executed", 3, seq.size());
        assertEquals("closeOutputStream", seq.get(0));
        assertEquals("attemptRollover", seq.get(1));
        assertEquals("attemptOpenFile", seq.get(2));
    }
}
