package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_STest {

    /**
     * Tests that {@code SizeAndTimeBasedArchiveRemover#getFilesInPeriod(Instant)} returns
     * exactly the files that belong to the period (day) represented by the supplied {@link Instant}.
     *
     * <p>The test creates a temporary directory with three log files:
     * <ul>
     *   <li>test-2023-01-01.0.log</li>
     *   <li>test-2023-01-01.1.log</li>
     *   <li>test-2023-01-02.0.log</li>
     * </ul>
     * The file name pattern used by the remover is {@code <tempDir>/test-%d{yyyy-MM-dd,UTC}.%i.log},
     * i.e. the date token is interpreted in UTC.  When the method is invoked with an {@code Instant}
     * representing 2023‑01‑01 UTC, it must return the first two files and exclude the third.
     */
    @Test
    public void testGetFilesInPeriod() throws IOException {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory and create test files inside it.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // Files that belong to 2023‑01‑01
            Files.createFile(tempDir.resolve("test-2023-01-01.0.log"));
            Files.createFile(tempDir.resolve("test-2023-01-01.1.log"));
            // File that belongs to a different day
            Files.createFile(tempDir.resolve("test-2023-01-02.0.log"));

            // -----------------------------------------------------------------
            // 2. Build a FileNamePattern that points to the temporary directory.
            //    The pattern uses UTC to avoid timezone‑related flakiness.
            // -----------------------------------------------------------------
            String pattern = tempDir.toAbsolutePath()
                    + File.separator + "test-%d{yyyy-MM-dd,UTC}.%i.log";
            FileNamePattern fnPattern = new FileNamePattern(pattern, new ContextBase());

            // -----------------------------------------------------------------
            // 3. Create a concrete subclass that exposes the protected method.
            //    SizeAndTimeBasedArchiveRemover requires a FileNamePattern and a
            //    RollingCalendar in its constructor.
            // -----------------------------------------------------------------
            class TestRemover extends SizeAndTimeBasedArchiveRemover {
                TestRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
                    super(fileNamePattern, rc);
                }

                public File[] publicGetFilesInPeriod(Instant instant) {
                    return super.getFilesInPeriod(instant);
                }
            }

            RollingCalendar rc = new RollingCalendar(fnPattern);
            TestRemover remover = new TestRemover(fnPattern, rc);

            // -----------------------------------------------------------------
            // 4. Invoke the method for the period 2023‑01‑01 (UTC).
            // -----------------------------------------------------------------
            Instant instantOfPeriod = Instant.parse("2023-01-01T12:00:00Z"); // any time on that day
            File[] filesInPeriod = remover.publicGetFilesInPeriod(instantOfPeriod);

            // -----------------------------------------------------------------
            // 5. Verify that exactly the two expected files are returned.
            // -----------------------------------------------------------------
            assertNotNull("Result must not be null", filesInPeriod);
            assertThat("Exactly two files should be returned",
                    filesInPeriod.length, is(2));

            // Convert to absolute paths for a reliable comparison
            String[] absolutePaths = new String[filesInPeriod.length];
            for (int i = 0; i < filesInPeriod.length; i++) {
                absolutePaths[i] = filesInPeriod[i].getAbsolutePath();
            }

            assertThat(absolutePaths, arrayContainingInAnyOrder(
                    tempDir.resolve("test-2023-01-01.0.log").toString(),
                    tempDir.resolve("test-2023-01-01.1.log").toString()
            ));
        } finally {
            // -----------------------------------------------------------------
            // 6. Clean up the temporary directory.
            // -----------------------------------------------------------------
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder()) // delete children before parent
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
