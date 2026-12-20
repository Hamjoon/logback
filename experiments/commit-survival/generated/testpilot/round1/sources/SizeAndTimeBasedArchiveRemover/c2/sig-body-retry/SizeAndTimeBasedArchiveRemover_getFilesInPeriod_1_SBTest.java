package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}.
 *
 * The test creates a temporary directory with two files that match a
 * deterministic stem‑regex. A mock {@code FileNamePattern} is injected so that
 * the method under test can locate the parent directory. The {@code
 * createStemRegex} method is overridden to return the known regex.
 */
public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_SBTest {

    /**
     * Concrete subclass that exposes the protected method and allows us to
     * inject a custom stem‑regex.
     */
    private static class TestableRemover extends SizeAndTimeBasedArchiveRemover {
        private final String stemRegex;

        TestableRemover(String stemRegex,
                        FileNamePattern fileNamePattern,
                        RollingCalendar rollingCalendar) {
            super(fileNamePattern, rollingCalendar);
            this.stemRegex = stemRegex;
        }

        // expose the protected method as public for the test
        public File[] invokeGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        // override to return the regex we control
        @Override
        protected String createStemRegex(Instant instant) {
            return stemRegex;
        }
    }

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- 1. set up a temporary directory with two matching files -----
        Path tempDir = Files.createTempDirectory("logback-test-");
        tempDir.toFile().deleteOnExit();

        File fileA = new File(tempDir.toFile(), "log-2023-01-01-0.txt");
        File fileB = new File(tempDir.toFile(), "log-2023-01-01-1.txt");
        assertTrue("could not create test file A", fileA.createNewFile());
        assertTrue("could not create test file B", fileB.createNewFile());

        // ----- 2. mock FileNamePattern so that convertMultipleArguments returns a file in the temp dir -----
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        // the method is called with index 0; we return fileA (any file in the same dir is fine)
        Mockito.when(mockPattern.convertMultipleArguments(Mockito.any(Instant.class), Mockito.eq(0)))
                .thenReturn(fileA.getAbsolutePath());

        // ----- 3. mock RollingCalendar (its behaviour is not used in this test) -----
        RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);

        // ----- 4. instantiate the testable remover with the mock objects -----
        String stemRegex = "log-2023-01-01-.*\\.txt"; // matches both files above
        TestableRemover remover = new TestableRemover(stemRegex, mockPattern, mockCalendar);

        // ----- 5. invoke the method under test -----
        File[] result = remover.invokeGetFilesInPeriod(Instant.now());

        // ----- 6. verify the result -----
        assertNotNull("result should not be null", result);
        // we expect exactly the two files we created (order is not guaranteed)
        assertThat("should find the two matching files",
                result,
                Matchers.arrayContainingInAnyOrder(fileA, fileB));
    }
}
