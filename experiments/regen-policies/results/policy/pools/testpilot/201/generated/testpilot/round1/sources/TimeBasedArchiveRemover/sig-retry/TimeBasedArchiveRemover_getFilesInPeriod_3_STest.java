package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory containing three files:
        //    log-2023-01-01.txt, log-2023-01-02.txt, log-2023-01-03.txt
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar_test");
        Files.createFile(tempDir.resolve("log-2023-01-01.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-02.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-03.txt"));

        // -----------------------------------------------------------------
        // 2. Initialise the remover with a pattern that points to the temp
        //    directory and uses a day‑level date token.
        // -----------------------------------------------------------------
        // pattern: <tempDir>/log-%d{yyyy-MM-dd}.txt
        String pattern = tempDir.toAbsolutePath().toString()
                + File.separator + "log-%d{yyyy-MM-dd}.txt";

        // FileNamePattern expects the raw pattern and a flag indicating whether
        // the pattern is a regular expression (false for the usual Logback syntax).
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, false);

        // RollingCalendar is built from the date pattern extracted from the
        // FileNamePattern. This mirrors the way Logback itself creates the
        // calendar for time‑based rolling.
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern.getDatePattern());

        // The constructor required by TimeBasedArchiveRemover.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // -----------------------------------------------------------------
        Method getFilesInPeriod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        getFilesInPeriod.setAccessible(true);

        // Instant representing the start of 2023‑01‑02 (UTC)
        Instant instantOfPeriod = LocalDate.of(2023, 1, 2)
                .atStartOfDay(ZoneOffset.UTC).toInstant();

        File[] files = (File[]) getFilesInPeriod.invoke(remover, instantOfPeriod);

        // -----------------------------------------------------------------
        // 4. Verify that only the file for 2023‑01‑02 is returned.
        // -----------------------------------------------------------------
        assertNotNull("Resulting file array must not be null", files);
        assertEquals("Exactly one file should match the requested period", 1, files.length);
        assertEquals("log-2023-01-02.txt", files[0].getName());

        // -----------------------------------------------------------------
        // 5. Clean up temporary files.
        // -----------------------------------------------------------------
        for (File f : tempDir.toFile().listFiles()) {
            f.delete();
        }
        tempDir.toFile().delete();
    }
}
