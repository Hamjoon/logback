package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedArchiveRemover#removeFolderIfEmpty(File)}.
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_STest {

    @Test
    public void testRemoveFolderIfEmpty() throws Exception {
        // Create a temporary parent directory for the test
        Path parent = Files.createTempDirectory("tbar_test");

        // 1) Empty directory – should be deleted
        File emptyDir = new File(parent.toFile(), "empty");
        assertTrue("Failed to create empty directory", emptyDir.mkdir());

        // 2) Non‑empty directory – should stay intact
        File nonEmptyDir = new File(parent.toFile(), "nonEmpty");
        assertTrue("Failed to create non‑empty directory", nonEmptyDir.mkdir());
        File innerFile = new File(nonEmptyDir, "file.txt");
        assertTrue("Failed to create file inside non‑empty directory", innerFile.createNewFile());

        // -------------------------------------------------
        // Construct the TimeBasedArchiveRemover with the
        // required constructor arguments.
        // -------------------------------------------------
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("dummyPattern", context);
        RollingCalendar rollingCalendar = new RollingCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(context); // optional, but mirrors typical usage

        // Invoke on the empty directory and verify it is removed
        remover.removeFolderIfEmpty(emptyDir);
        assertFalse("Empty directory should have been deleted", emptyDir.exists());

        // Invoke on the non‑empty directory and verify it is NOT removed
        remover.removeFolderIfEmpty(nonEmptyDir);
        assertTrue("Non‑empty directory should remain", nonEmptyDir.exists());

        // Clean‑up the temporary files/directories
        innerFile.delete();
        nonEmptyDir.delete();
        parent.toFile().delete();
    }
}
