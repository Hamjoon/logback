package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getParentDir_7_SBTest {

    @Test
    public void testGetParentDir() throws IOException {
        // ----- Normal file case -------------------------------------------------
        // Create a temporary file; the file will be placed in the default temporary‑directory.
        File tempFile = File.createTempFile("tba_remover_test", ".tmp");
        // Ensure the file is removed after the JVM exits (good practice for unit tests).
        tempFile.deleteOnExit();

        // Expected parent is the absolute parent directory of the temporary file.
        File expectedParent = tempFile.getAbsoluteFile().getParentFile();

        // The class under test requires a FileNamePattern and a RollingCalendar.
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", false);
        RollingCalendar rollingCalendar = new RollingCalendar();

        // Create the remover with the required constructor arguments.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Invoke the method.
        File actualParent = remover.getParentDir(tempFile);

        // Verify that the returned File equals the expected parent directory.
        assertEquals("Parent directory should be the absolute parent of the file",
                expectedParent, actualParent);

        // ----- Root directory case -----------------------------------------------
        // On most platforms the root directory has no parent.
        File root = new File(File.separator);
        File rootParent = remover.getParentDir(root);

        // The method should return null when there is no parent.
        assertNull("Root directory should have no parent", rootParent);
    }
}
