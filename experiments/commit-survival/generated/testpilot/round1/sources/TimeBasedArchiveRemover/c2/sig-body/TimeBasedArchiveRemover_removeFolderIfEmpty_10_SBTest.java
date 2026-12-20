package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_SBTest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // Create a temporary root directory for the test
        Path root = Files.createTempDirectory("tbar_test_root");
        root.toFile().deleteOnExit();

        // 1. Empty directory – should be removed
        Path emptyDir = Files.createDirectory(root.resolve("empty"));
        emptyDir.toFile().deleteOnExit(); // in case deletion fails, ensure cleanup

        // 2. Non‑empty directory – should stay
        Path nonEmptyDir = Files.createDirectory(root.resolve("nonEmpty"));
        Files.createFile(nonEmptyDir.resolve("file.txt"));
        nonEmptyDir.toFile().deleteOnExit();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Invoke the method on the empty directory
        remover.removeFolderIfEmpty(emptyDir.toFile());

        // Verify that the empty directory has been deleted
        assertThat("Empty directory should be removed", emptyDir.toFile().exists(), Matchers.is(false));

        // Invoke the method on the non‑empty directory
        remover.removeFolderIfEmpty(nonEmptyDir.toFile());

        // Verify that the non‑empty directory is still present
        assertThat("Non‑empty directory should remain", nonEmptyDir.toFile().exists(), Matchers.is(true));

        // Clean up the temporary root directory recursively
        deleteRecursively(root.toFile());
    }

    // Helper to delete a directory tree
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
