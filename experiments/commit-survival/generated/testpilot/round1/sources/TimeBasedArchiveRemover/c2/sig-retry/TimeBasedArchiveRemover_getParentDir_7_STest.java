package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getParentDir_7_STest {

    @Test
    public void testGetParentDir() throws Exception {
        // -----------------------------------------------------------------
        // Build the minimal objects required by the TimeBasedArchiveRemover ctor
        // -----------------------------------------------------------------
        FileNamePattern fileNamePattern = new FileNamePattern("dummy", new ContextBase());

        // RollingCalendar is abstract – provide a no‑op implementation sufficient for the test
        RollingCalendar rollingCalendar = new RollingCalendar() {
            @Override
            public Date getNextTriggeringDate(Date now) {
                // The test does not depend on this method, so returning null is fine
                return null;
            }
        };

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // -------------------------------------------------
        // 1. Normal case – a file that resides in a real directory
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar_test_dir");
        File fileInTempDir = new File(tempDir.toFile(), "sample.log");
        // create the file so that the path really exists
        assertTrue("Unable to create temporary file", fileInTempDir.createNewFile());

        File parent = remover.getParentDir(fileInTempDir);
        assertNotNull("Parent directory should not be null for a regular file", parent);
        assertEquals("Parent directory path is incorrect",
                tempDir.toFile().getAbsolutePath(),
                parent.getAbsolutePath());

        // -------------------------------------------------
        // 2. Edge case – null argument
        // -------------------------------------------------
        assertNull("getParentDir(null) should return null", remover.getParentDir(null));

        // -------------------------------------------------
        // 3. Edge case – a file with no parent (simple relative name)
        // -------------------------------------------------
        File simpleFile = new File("orphan.txt");
        // The file does not need to exist; we only care about the parent resolution
        File parentOfSimple = remover.getParentDir(simpleFile);
        assertNull("A file without a path component should have a null parent", parentOfSimple);

        // Cleanup temporary resources
        fileInTempDir.delete();
        tempDir.toFile().delete();
    }
}
