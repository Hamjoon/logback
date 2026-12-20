package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#findHighestCounter(File[], String)}.
 * The test creates a temporary directory with a few files whose names contain
 * numeric counters. It then verifies that the method returns the highest
 * counter value present among the supplied files.
 *
 * The original test failed because it passed a non‑matching file
 * ("unrelated.txt") to {@code findHighestCounter}.  The implementation
 * expects *all* supplied files to match the supplied regular expression and
 * throws an {@code IllegalStateException} otherwise.  The fix filters the
 * file list so that only files that conform to the pattern are supplied.
 */
public class FileFilterUtil_findHighestCounter_6_SBTest {

    @Test
    public void testFindHighestCounter() throws IOException {
        // Create a temporary directory that will be automatically deleted on JVM exit
        Path tempDir = Files.createTempDirectory("ffu_test");
        tempDir.toFile().deleteOnExit();

        // Helper to create a file with a given name inside the temp directory
        java.util.function.Consumer<String> createFile = name -> {
            try {
                Path p = tempDir.resolve(name);
                Files.createFile(p);
                p.toFile().deleteOnExit();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        };

        // Files with counters 5, 10, 3 (the highest is 10)
        createFile.accept("logfile.5.txt");
        createFile.accept("logfile.10.txt");
        createFile.accept("logfile.3.txt");

        // Also add a non‑matching file to ensure it does NOT affect the result
        createFile.accept("unrelated.txt");

        // Build the File[] array containing **only** the matching files
        File[] files = tempDir.toFile().listFiles(
                (dir, name) -> name.matches("logfile\\.(\\d+)\\.txt"));
        assertNotNull("Temp directory should contain files", files);
        assertThat("There should be 3 matching files in the temp directory", files.length, is(3));

        // The stem regex captures the numeric part between the first dot and the last dot
        String stemRegex = "logfile\\.(\\d+)\\.txt";

        // Invoke the method under test
        int highest = FileFilterUtil.findHighestCounter(files, stemRegex);

        // Verify that the highest counter (10) is returned
        assertEquals("The highest counter should be 10", 10, highest);
    }
}
