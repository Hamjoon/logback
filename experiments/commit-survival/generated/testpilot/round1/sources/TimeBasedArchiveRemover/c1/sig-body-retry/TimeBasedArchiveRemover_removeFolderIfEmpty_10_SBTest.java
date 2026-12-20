package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link TimeBasedArchiveRemover#removeFolderIfEmpty(java.io.File)}.
 * The test creates a temporary directory structure containing an empty
 * sub‑directory and a non‑empty sub‑directory, invokes the method on each,
 * and verifies that only the empty directory is removed.
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_SBTest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // ----- set up a temporary directory hierarchy -----
        Path root = Files.createTempDirectory("tbarRoot");
        // an empty directory that should be removed
        Path emptyDir = Files.createDirectory(root.resolve("empty"));
        // a non‑empty directory that must stay
        Path nonEmptyDir = Files.createDirectory(root.resolve("nonempty"));
        Files.createFile(nonEmptyDir.resolve("someFile.txt"));

        // ----- instantiate the remover (requires a FileNamePattern and a RollingCalendar) -----
        FileNamePattern pattern = new FileNamePattern("dummy", null);
        RollingCalendar calendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(pattern, calendar);
        remover.setContext(new ContextBase());

        // ----- invoke on the empty directory and verify removal -----
        remover.removeFolderIfEmpty(emptyDir.toFile());
        assertFalse("Empty directory should have been removed", Files.exists(emptyDir));

        // ----- invoke on the non‑empty directory and verify it stays -----
        remover.removeFolderIfEmpty(nonEmptyDir.toFile());
        assertTrue("Non‑empty directory must remain", Files.isDirectory(nonEmptyDir));

        // ----- clean up the temporary files -----
        Files.deleteIfExists(nonEmptyDir.resolve("someFile.txt"));
        Files.deleteIfExists(nonEmptyDir);
        Files.deleteIfExists(root);
    }
}
