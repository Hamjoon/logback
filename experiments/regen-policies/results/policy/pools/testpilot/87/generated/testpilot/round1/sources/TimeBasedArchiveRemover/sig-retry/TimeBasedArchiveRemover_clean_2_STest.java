package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_STest {

    @Test
    public void testClean() throws IOException {
        // ----- arrange -------------------------------------------------------
        // fixed "now" instant for deterministic behaviour
        Instant now = Instant.parse("2023-01-04T00:00:00Z");
        ZoneId utc = ZoneId.of("UTC");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(utc);

        // temporary directory that will hold the test files
        Path tempDir = Files.createTempDirectory("tbar-test-");
        tempDir.toFile().deleteOnExit();

        // create three files: today, yesterday, day‑before‑yesterday
        String[] dates = {
                df.format(now),                                 // 2023-01-04
                df.format(now.minusSeconds(24 * 60 * 60)),      // 2023-01-03
                df.format(now.minusSeconds(2 * 24 * 60 * 60))   // 2023-01-02
        };
        for (String d : dates) {
            Path p = tempDir.resolve("log-" + d + ".txt");
            Files.writeString(p, "dummy");
            p.toFile().deleteOnExit();
        }

        // build the file name pattern that TimeBasedArchiveRemover expects
        String pattern = tempDir.toAbsolutePath().toString() + "/log-%d{yyyy-MM-dd}.txt";

        // mock Logback context (only needed for the FileNamePattern constructor)
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty(Mockito.anyString())).thenReturn(null);

        // ----- build the remover --------------------------------------------
        // FileNamePattern used both by the remover and the RollingCalendar
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        // RollingCalendar needs the same pattern and a time‑zone
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern,
                TimeZone.getTimeZone("UTC"));

        // construct the remover with the required arguments
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern,
                rollingCalendar);
        remover.setContext(mockContext);
        remover.setMaxHistory(2);               // keep the two most recent files

        // ----- act -----------------------------------------------------------
        // invoke the clean method with the deterministic "now"
        remover.clean(now);

        // ----- assert --------------------------------------------------------
        // the file for 2023‑01‑02 should have been deleted
        Path deleted = tempDir.resolve("log-" + dates[2] + ".txt");
        assertFalse("File older than maxHistory should be removed", Files.exists(deleted));

        // the two newest files must still exist
        Path keep1 = tempDir.resolve("log-" + dates[0] + ".txt");
        Path keep2 = tempDir.resolve("log-" + dates[1] + ".txt");
        assertTrue("Most recent file must be kept", Files.exists(keep1));
        assertTrue("Second most recent file must be kept", Files.exists(keep2));
    }
}
