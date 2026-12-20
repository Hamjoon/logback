package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;

/**
 * Tests for {@link TimeBasedArchiveRemover#removeFolderIfEmpty(java.io.File)}.
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_SBTest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // construct the remover with the required arguments
        FileNamePattern fileNamePattern = new FileNamePattern("dummy", new ContextBase());
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // ----- case 1: empty directory should be removed -----
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        assertTrue("Temp directory should exist before removal", emptyDir.exists());

        remover.removeFolderIfEmpty(emptyDir);

        assertFalse("Empty directory should be deleted", emptyDir.exists());

        // ----- case 2: non‑empty directory must stay intact -----
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();

        // create a file inside the directory
        Path innerFilePath = Files.createTempFile(nonEmptyDirPath, "inner", ".txt");
        File innerFile = innerFilePath.toFile();
        assertTrue("Inner file should exist before removal", innerFile.exists());

        remover.removeFolderIfEmpty(nonEmptyDir);

        // directory must still exist
        assertTrue("Non‑empty directory must not be deleted", nonEmptyDir.exists());
        // inner file must still exist
        assertTrue("Inner file must still exist after removal attempt", innerFile.exists());

        // clean up
        innerFile.delete();
        nonEmptyDir.delete();
    }
}
