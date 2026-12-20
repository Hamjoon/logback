package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_STest {

    @Test
    public void testClean() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will hold the dummy log files
        Path tempDir = Files.createTempDirectory("tbarTest");
        tempDir.toFile().deleteOnExit();

        // two log files: one that should be removed, one that should stay
        File olderFile = new File(tempDir.toFile(), "log-2023-01-01.txt");
        File newerFile = new File(tempDir.toFile(), "log-2023-01-02.txt");
        assertTrue("could not create older file", olderFile.createNewFile());
        assertTrue("could not create newer file", newerFile.createNewFile());

        // set the last‑modified timestamps to match the dates encoded in the names
        olderFile.setLastModified(Instant.parse("2023-01-01T00:00:00Z").toEpochMilli());
        newerFile.setLastModified(Instant.parse("2023-01-02T00:00:00Z").toEpochMilli());

        // build a file‑name pattern that points to the temporary directory
        String pattern = tempDir.resolve("log-%d{yyyy-MM-dd}.txt").toString();
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, (Context) null);

        // RollingCalendar needs the date pattern used in the file name pattern
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        // configure the remover: keep only the most recent 1 day of archives
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        Context context = new ContextBase();               // simple context implementation
        remover.setContext(context);
        remover.setMaxHistory(1);                         // keep only the last day
        remover.start();                                  // initialise internal state

        // ----- act -----------------------------------------------------------
        // invoke clean as if the current instant is 2023‑01‑03
        remover.clean(Instant.parse("2023-01-03T00:00:00Z").toEpochMilli());

        // ----- assert --------------------------------------------------------
        // the file from 2023‑01‑01 should have been deleted
        assertFalse("older file should have been removed", olderFile.exists());
        // the file from 2023‑01‑02 should still be present
        assertTrue("newer file should remain", newerFile.exists());

        // clean up (in case the test fails before the JVM deletes the temp dir)
        newerFile.delete();
        Files.deleteIfExists(tempDir);
    }
}
