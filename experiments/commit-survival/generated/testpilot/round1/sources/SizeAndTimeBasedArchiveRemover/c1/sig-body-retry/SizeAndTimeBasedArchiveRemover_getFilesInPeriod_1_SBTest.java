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

        TestRemover(FileNamePattern fileNamePattern,
                    RollingCalendar rc,
                    File parentDir,
                    String stemRegex) {
            super(fileNamePattern, rc);
            this.parentDir = parentDir;
            this.stemRegex = stemRegex;
        }

        // expose the protected method for the test
        public File[] callGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        // The original methods are protected in the super‑class; we override them
        // to return deterministic values for the test.
        public File getParentDir(File archive0) {
            return parentDir;
        }

        public String createStemRegex(Instant instant) {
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
        // 2. Mock the collaborators used by SizeAndTimeBasedArchiveRemover
        // --------------------------------------------------------------------
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);
        Instant anyInstant = Instant.now();

        // The remover will call convertMultipleArguments(instant, 0) to obtain a
        // dummy archive file name. We make it point inside the temporary directory.
        Mockito.when(mockPattern.convertMultipleArguments(Mockito.eq(anyInstant), Mockito.eq(0)))
                .thenReturn(new File(tempDir, "dummy").getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Instantiate the test remover
        // --------------------------------------------------------------------
        String stemRegex = "log-.*\\.txt"; // matches the two "log-*.txt" files
        TestRemover remover = new TestRemover(mockPattern, mockCalendar, tempDir, stemRegex);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------------
        File[] result = remover.callGetFilesInPeriod(anyInstant);

        // --------------------------------------------------------------------
        // 5. Verify the result contains exactly the matching files (order not important)
        // --------------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        String[] resultPaths = Arrays.stream(result).map(File::getAbsolutePath).toArray(String[]::new);

        assertThat("Exactly two files should be returned", resultPaths, arrayWithSize(2));
        assertThat("Result should contain the first matching file",
                resultPaths, hasItemInArray(matching1.getAbsolutePath()));
        assertThat("Result should contain the second matching file",
                resultPaths, hasItemInArray(matching2.getAbsolutePath()));
        assertThat("Result must not contain the non‑matching file",
                resultPaths, not(hasItemInArray(nonMatching.getAbsolutePath())));
    }
}
