package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will hold the test log files
        Path tempDir = Files.createTempDirectory("tbar_test");
        tempDir.toFile().deleteOnExit();

        // pattern that points to the temporary directory and uses a daily date token
        // e.g. /tmp/.../log-2023-01-01.txt
        String pattern = tempDir.toAbsolutePath().toString() + File.separator + "log-%d{yyyy-MM-dd}.txt";

        // instantiate the remover and configure it
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(new ContextBase());
        remover.setFileNamePattern(pattern);
        // the remover lazily creates its internal FileNamePattern, so we force initialization
        remover.start();

        // create three files, each belonging to a different day
        Files.createFile(tempDir.resolve("log-2023-01-01.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-02.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-03.txt"));

        // the instant we want to query – any instant on 2023‑01‑02 should map to that day
        Instant instantOfInterest = ZonedDateTime.of(
                2023, 1, 2, 12, 0, 0, 0, ZoneId.systemDefault()
        ).toInstant();

        // ----- act -----------------------------------------------------------
        File[] filesInPeriod = remover.getFilesInPeriod(instantOfInterest);

        // ----- assert --------------------------------------------------------
        assertNotNull("Returned array must not be null", filesInPeriod);
        assertEquals("Exactly one file should belong to the requested period", 1, filesInPeriod.length);
        assertTrue("Returned file must be the one for 2023-01-02",
                filesInPeriod[0].getName().equals("log-2023-01-02.txt"));
    }
}
