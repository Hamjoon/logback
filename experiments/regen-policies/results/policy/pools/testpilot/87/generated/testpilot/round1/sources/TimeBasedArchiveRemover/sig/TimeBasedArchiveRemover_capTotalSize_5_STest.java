package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_STest {

    @Test
    public void testCapTotalSize() throws IOException {
        // ----- set up a temporary directory with three archive files -----
        Path tempDir = Files.createTempDirectory("tbar_test");
        try {
            // pattern: <tempDir>/test-<date>.log
            String patternStr = tempDir.toAbsolutePath().toString() + "/test-%d{yyyy-MM-dd}.log";
            FileNamePattern fileNamePattern = new FileNamePattern(patternStr, null);

            // Helper to format dates for file names
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // Create three files with known sizes and timestamps
            // file1 (oldest) – 100 bytes
            Path file1 = tempDir.resolve("test-" + LocalDate.of(2023, 1, 1).format(dtf) + ".log");
            Files.write(file1, new byte[100]);
            Files.setLastModifiedTime(file1, FileTime.from(Instant.parse("2023-01-01T00:00:00Z")));

            // file2 (middle) – 80 bytes
            Path file2 = tempDir.resolve("test-" + LocalDate.of(2023, 1, 2).format(dtf) + ".log");
            Files.write(file2, new byte[80]);
            Files.setLastModifiedTime(file2, FileTime.from(Instant.parse("2023-01-02T00:00:00Z")));

            // file3 (newest) – 60 bytes
            Path file3 = tempDir.resolve("test-" + LocalDate.of(2023, 1, 3).format(dtf) + ".log");
            Files.write(file3, new byte[60]);
            Files.setLastModifiedTime(file3, FileTime.from(Instant.parse("2023-01-03T00:00:00Z")));

            // ----- configure the remover -----
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
            remover.setContext(new ContextBase());
            remover.setFileNamePattern(fileNamePattern);
            // Set max total size to 150 bytes (so we must delete the oldest file)
            remover.setMaxTotalSize(new FileSize(150));

            // ----- invoke the method under test -----
            remover.capTotalSize(Instant.now());

            // ----- verify that only the newest files remain -----
            assertFalse("Oldest file should have been deleted", Files.exists(file1));
            assertTrue("Middle file should remain", Files.exists(file2));
            assertTrue("Newest file should remain", Files.exists(file3));

            // Verify total size is now <= 150 bytes
            long totalSize = Files.size(file2) + Files.size(file3);
            assertTrue("Total size after capping should be <= 150", totalSize <= 150);
        } finally {
            // Clean up the temporary directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
