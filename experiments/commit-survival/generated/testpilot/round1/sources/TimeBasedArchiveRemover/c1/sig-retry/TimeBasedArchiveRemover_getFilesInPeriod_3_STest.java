package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link TimeBasedArchiveRemover}. The test creates a temporary directory with
 * two log files whose names contain a date token. It then asks the remover for
 * the files that belong to the period that contains a given instant and verifies
 * that only the expected file is returned.
 */
public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws IOException {
        // ----- set up a temporary directory with two dated log files -----
        Path tempDir = Files.createTempDirectory("tbar_test");
        try {
            // pattern: <tempDir>/log.%d{yyyy-MM-dd}.txt
            String pattern = tempDir.resolve("log.%d{yyyy-MM-dd}.txt").toString();

            // create files for 2023-01-01 and 2023-01-02
            Path file1 = tempDir.resolve("log.2023-01-01.txt");
            Path file2 = tempDir.resolve("log.2023-01-02.txt");
            Files.createFile(file1);
            Files.createFile(file2);

            // ----- configure the remover -----
            ContextBase context = new ContextBase();
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, context);
            RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern);
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
            // No explicit start() method is required; the constructor fully initialises the remover.

            // ----- invoke the method under test -----
            Instant instantInFirstDay = Instant.parse("2023-01-01T12:00:00Z");
            File[] filesInPeriod = remover.getFilesInPeriod(instantInFirstDay);

            // ----- verify that only the file for 2023‑01‑01 is returned -----
            assertNotNull("Result must not be null", filesInPeriod);
            assertThat("Exactly one file should be returned", filesInPeriod.length, is(1));
            assertThat("Returned file should be the one for 2023‑01‑01",
                    filesInPeriod[0].getName(), equalTo("log.2023-01-01.txt"));

            // also verify that a different instant returns the other file
            Instant instantInSecondDay = Instant.parse("2023-01-02T03:00:00Z");
            File[] filesInSecondPeriod = remover.getFilesInPeriod(instantInSecondDay);
            assertNotNull(filesInSecondPeriod);
            assertThat(filesInSecondPeriod.length, is(1));
            assertThat(filesInSecondPeriod[0].getName(), equalTo("log.2023-01-02.txt"));
        } finally {
            // ----- clean up the temporary directory -----
            // delete files first, then the directory (reverse order)
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
