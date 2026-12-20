package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanPeriod_4_STest {

    @Test
    public void testCleanPeriod() throws IOException {
        // 1. create a temporary directory that will hold the fake log files
        Path tempDir = Files.createTempDirectory("tbar-test-");
        try {
            // 2. create two files that match the pattern "log-YYYY-MM-DD.log"
            Path olderFile = Files.createFile(tempDir.resolve("log-2023-01-01.log"));
            Path newerFile = Files.createFile(tempDir.resolve("log-2023-01-02.log"));

            // 3. configure a TimeBasedArchiveRemover that points to the temp directory
            //    – the pattern that matches the files we just created
            FileNamePattern fnPattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", null);
            //    – a RollingCalendar (default constructor is sufficient for the test)
            RollingCalendar rc = new RollingCalendar();
            //    – the remover itself
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnPattern, rc);
            remover.setContext(new ContextBase());

            // tell the remover where to look (the directory is derived from the current file name)
            remover.setCurrentFileName(tempDir.resolve("log-2023-01-02.log").toString());

            // keep only the most recent period
            remover.setMaxHistory(1);
            // size cap – the API expects a long (bytes)
            remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize());
            // do not clean on start – we will invoke cleanPeriod manually
            remover.setCleanHistoryOnStart(false);
            // initialise the component
            remover.start();

            // 4. invoke cleanPeriod for the older day
            //    The instant corresponds to the start of the period we want to clean.
            remover.cleanPeriod(Instant.parse("2023-01-01T00:00:00Z"));

            // 5. verify that the older file has been removed and the newer one is still present
            assertFalse("Older file should have been deleted", Files.exists(olderFile));
            assertTrue("Newer file must remain untouched", Files.exists(newerFile));
        } finally {
            // 6. clean up the temporary directory
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }
}
