package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Arrays;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The test creates a temporary directory
 * with a few files, configures a concrete subclass to return a predictable
 * parent directory and stem‑regex, and verifies that only the files matching
 * the regex are returned.
 */
public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_SBTest {

    /**
     * Concrete subclass that exposes {@code getFilesInPeriod} and overrides the
     * methods that would otherwise depend on the full Logback infrastructure.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {
        private final File parentDir;
        private final String stemRegex;

        TestRemover(File parentDir, String stemRegex) {
            this.parentDir = parentDir;
            this.stemRegex = stemRegex;
        }

        // expose the protected method for the test
        public File[] callGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        @Override
        protected File getParentDir(File archive0) {
            // ignore the archive0 argument – we already know the directory
            return parentDir;
        }

        @Override
        protected String createStemRegex(Instant instant) {
            // return the regex supplied at construction time
            return stemRegex;
        }
    }

    @Test
    public void testGetFilesInPeriod() throws IOException, NoSuchFieldException, IllegalAccessException {
        // --------------------------------------------------------------------
        // 1. Set up a temporary directory with a known set of files
        // --------------------------------------------------------------------
        File tempDir = java.nio.file.Files.createTempDirectory("sizeAndTimeTest").toFile();
        tempDir.deleteOnExit();

        // files that should match the regex
        File matching1 = new File(tempDir, "log-2023-01-01-0.txt");
        File matching2 = new File(tempDir, "log-2023-01-01-1.txt");
        // file that should NOT match
        File nonMatching = new File(tempDir, "other.log");

        // create the files on disk
        assertTrue(matching1.createNewFile());
        assertTrue(matching2.createNewFile());
        assertTrue(nonMatching.createNewFile());

        // --------------------------------------------------------------------
        // 2. Mock the FileNamePattern used inside the remover
        // --------------------------------------------------------------------
        // The real SizeAndTimeBasedArchiveRemover expects a field named
        // "fileNamePattern" with a method convertMultipleArguments(Instant, int)
        // returning a String that represents the archive file name.
        // We mock it to return a dummy path inside the temporary directory.
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        Instant anyInstant = Instant.now();
        Mockito.when(mockPattern.convertMultipleArguments(Mockito.eq(anyInstant), Mockito.eq(0)))
                .thenReturn(new File(tempDir, "dummy").getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Instantiate the test remover and inject the mock pattern
        // --------------------------------------------------------------------
        String stemRegex = "log-.*\\.txt"; // matches the two "log-*.txt" files
        TestRemover remover = new TestRemover(tempDir, stemRegex);

        // inject the mock into the protected field
        Field patternField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(remover, mockPattern);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------------
        File[] result = remover.callGetFilesInPeriod(anyInstant);

        // --------------------------------------------------------------------
        // 5. Verify the result contains exactly the matching files (order not important)
        // --------------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        // Convert to a list of absolute paths for easier comparison
        String[] resultPaths = Arrays.stream(result).map(File::getAbsolutePath).toArray(String[]::new);
        assertThat("Exactly two files should be returned", resultPaths, arrayWithSize(2));
        assertThat("Result should contain the first matching file",
                resultPaths, hasItemInArray(matching1.getAbsolutePath()));
        assertThat("Result should contain the second matching file",
                resultPaths, hasItemInArray(matching2.getAbsolutePath()));
        // Ensure the non‑matching file is not present
        assertThat("Result must not contain the non‑matching file",
                resultPaths, not(hasItemInArray(nonMatching.getAbsolutePath())));
    }
}
