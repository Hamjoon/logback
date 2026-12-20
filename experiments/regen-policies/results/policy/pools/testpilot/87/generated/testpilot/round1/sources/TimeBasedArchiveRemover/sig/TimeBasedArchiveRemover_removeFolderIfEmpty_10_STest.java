package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link TimeBasedArchiveRemover#removeFolderIfEmpty(File)}.
 *
 * The test verifies two scenarios in a single @Test method:
 * <ul>
 *   <li>An empty directory is removed.</li>
 *   <li>A non‑empty directory is left untouched.</li>
 * </ul>
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_STest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // Instance of the class under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // -------------------------------------------------
        // 1. Empty directory – should be deleted
        // -------------------------------------------------
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        assertTrue("Temporary empty directory must exist before removal", emptyDir.exists());

        remover.removeFolderIfEmpty(emptyDir);

        assertFalse("Empty directory should have been deleted", emptyDir.exists());

        // -------------------------------------------------
        // 2. Non‑empty directory – should stay
        // -------------------------------------------------
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();

        // create a file inside the directory to make it non‑empty
        Path innerFilePath = Files.createTempFile(nonEmptyDirPath, "inner", ".txt");
        File innerFile = innerFilePath.toFile();
        assertTrue("Inner file must exist", innerFile.exists());

        remover.removeFolderIfEmpty(nonEmptyDir);

        assertTrue("Non‑empty directory must remain", nonEmptyDir.exists());
        assertTrue("Inner file must still exist", innerFile.exists());

        // Cleanup the resources created for the non‑empty case
        Files.deleteIfExists(innerFilePath);
        Files.deleteIfExists(nonEmptyDirPath);
    }
}
