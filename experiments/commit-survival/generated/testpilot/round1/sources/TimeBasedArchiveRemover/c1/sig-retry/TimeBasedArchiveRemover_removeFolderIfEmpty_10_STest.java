package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_STest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // ----- scenario 1: empty directory should be removed -----
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        // sanity check
        assertTrue("Temp directory should exist before removal", emptyDir.exists());
        assertEquals("Directory should be empty", 0, emptyDir.list().length);

        // TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For the purpose of this test we can safely pass nulls because
        // removeFolderIfEmpty does not depend on them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);
        remover.removeFolderIfEmpty(emptyDir);

        // after removal the directory must no longer exist
        assertFalse("Empty directory should have been deleted", emptyDir.exists());

        // ----- scenario 2: non‑empty directory must stay intact -----
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        // create a file inside the directory
        Path innerFile = Files.createFile(nonEmptyDirPath.resolve("dummy.txt"));
        assertTrue("Inner file should exist", innerFile.toFile().exists());

        // sanity check that the directory is not empty
        assertTrue("Directory should contain at least one entry", nonEmptyDir.list().length > 0);

        remover.removeFolderIfEmpty(nonEmptyDir);

        // the directory must still exist and still contain the file
        assertTrue("Non‑empty directory must not be deleted", nonEmptyDir.exists());
        assertTrue("Inner file must still exist after attempted removal", innerFile.toFile().exists());

        // clean up
        Files.deleteIfExists(innerFile);
        Files.deleteIfExists(nonEmptyDirPath);
    }
}
