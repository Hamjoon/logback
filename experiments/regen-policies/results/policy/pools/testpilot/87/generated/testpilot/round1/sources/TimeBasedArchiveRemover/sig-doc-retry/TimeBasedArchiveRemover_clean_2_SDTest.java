package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_SDTest {

    @Test
    public void testClean() throws IOException {
        // ----- 1. set‑up a temporary directory with two log files (today & yesterday) -----
        File tempDir = Files.createTempDirectory("tbar-test-").toFile();
        tempDir.deleteOnExit();

        // pattern: <tempDir>/log-<date>.log   where <date> is yyyy-MM-dd
        String pattern = new File(tempDir, "log-%d{yyyy-MM-dd}.log").getAbsolutePath();

        // create a file for today
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        String todayStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        File todayFile = new File(tempDir, "log-" + todayStr + ".log");
        assertTrue("today file should be created", todayFile.createNewFile());

        // create a file for yesterday (should be removed)
        LocalDate yesterday = today.minusDays(1);
        String yesterdayStr = yesterday.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        File yesterdayFile = new File(tempDir, "log-" + yesterdayStr + ".log");
        assertTrue("yesterday file should be created", yesterdayFile.createNewFile());

        // ----- 2. configure the TimeBasedArchiveRemover -----
        // mock a minimal Context – the remover only needs it for the FileNamePattern
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("mockContext");

        // Build the objects required by the constructor
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern);

        // Create the remover with the proper constructor
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(mockContext);
        // keep only the last 1 day (i.e. files older than today are removed)
        remover.setMaxHistory(1);
        // a generous size cap so that size does not influence the result
        remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize());

        // ----- 3. invoke clean() with the current time -----
        remover.clean(System.currentTimeMillis());

        // ----- 4. verify that only the yesterday file has been removed -----
        assertFalse("yesterday's file must be deleted", yesterdayFile.exists());
        assertTrue("today's file must remain", todayFile.exists());

        // clean up the temporary directory (in case the test fails before deletion)
        todayFile.delete();
        tempDir.delete();
    }
}
