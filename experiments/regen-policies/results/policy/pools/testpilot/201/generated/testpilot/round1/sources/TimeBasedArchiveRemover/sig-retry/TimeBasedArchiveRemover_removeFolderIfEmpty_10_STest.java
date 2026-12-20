package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_STest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // ----- Scenario 1: empty directory should be removed -----
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        assertTrue("Temp empty directory must exist before test", emptyDir.exists());

        // construct the remover with the required constructor arguments
        FileNamePattern fileNamePattern = new FileNamePattern("dummy", new ContextBase());
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, Locale.getDefault());
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // invoke the method under test
        remover.removeFolderIfEmpty(emptyDir);

        // the directory should have been deleted
        assertFalse("Empty directory should be removed", emptyDir.exists());

        // ----- Scenario 2: non‑empty directory must stay intact -----
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        // create a dummy file inside the directory
        File innerFile = new File(nonEmptyDir, "dummy.txt");
        assertTrue("Failed to create inner file", innerFile.createNewFile());

        assertTrue("Non‑empty directory must exist before test", nonEmptyDir.exists());
        assertTrue("Inner file must exist before test", innerFile.exists());

        // invoke the method again on a non‑empty directory
        remover.removeFolderIfEmpty(nonEmptyDir);

        // directory and its content must still exist
        assertTrue("Non‑empty directory must NOT be removed", nonEmptyDir.exists());
        assertTrue("Inner file must still exist", innerFile.exists());

        // clean up
        assertTrue("Failed to delete inner file", innerFile.delete());
        assertTrue("Failed to delete non‑empty directory", nonEmptyDir.delete());
    }
}
