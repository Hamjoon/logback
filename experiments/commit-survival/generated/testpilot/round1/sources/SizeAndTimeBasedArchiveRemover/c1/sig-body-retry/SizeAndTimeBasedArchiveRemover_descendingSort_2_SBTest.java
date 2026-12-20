package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.time.Instant;
import java.util.Arrays;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The test creates a concrete subclass
 * that overrides {@code createStemRegex(Instant)} so that we can control the
 * regular‑expression used to extract the index from file names.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    /**
     * Concrete subclass exposing the protected {@code descendingSort} method and
     * providing a deterministic regex for the test.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        /** Construct the remover with dummy arguments required by the superclass. */
        TestRemover() {
            super(
                // a dummy FileNamePattern – the pattern itself is irrelevant for this test
                new FileNamePattern("file-%i.log", new ContextBase()),
                // a minimal RollingCalendar implementation – only the abstract methods are needed
                new RollingCalendar() {
                    @Override
                    public long getNextTriggeringDate(long now) {
                        // No rolling logic needed for the test
                        return now;
                    }

                    @Override
                    public String getCurrentPeriodsFileNamePattern() {
                        return null;
                    }

                    @Override
                    public String getDatePattern() {
                        return null;
                    }
                });
        }

        /** expose the protected method for the test */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }

        /** return a simple regex that captures a numeric index after "file-" */
        @Override
        protected String createStemRegex(Instant instant) {
            // matches names like "file-12.log" and captures the number (group 1)
            return "file-(\\d+)\\.log";
        }
    }

    @Test
    public void testDescendingSort() {
        // Arrange: unsorted array of files whose names contain an index
        File f1 = new File("file-1.log");
        File f2 = new File("file-3.log");
        File f3 = new File("file-2.log");
        File[] files = new File[] { f1, f2, f3 };

        // Act: invoke the method under test
        TestRemover remover = new TestRemover();
        remover.callDescendingSort(files, Instant.now());

        // Assert: files should be sorted in descending order of the captured index
        assertThat(
                "files should be sorted descending by index",
                Arrays.asList(files),
                contains(f2, f3, f1));
    }
}
