package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_SDTest {

    @Test
    public void testClean() throws Exception {
        // ----- 1. create a temporary directory that will hold the fake log files -----
        Path tempDir = Files.createTempDirectory("tbar-test-");
        tempDir.toFile().deleteOnExit();

        // ----- 2. create three files whose names encode dates -----
        // pattern: log-YYYY-MM-DD.log
        String[] dates = {"2023-01-01", "2023-01-02", "2023-01-03"};
        for (String d : dates) {
            Path p = tempDir.resolve("log-" + d + ".log");
            Files.createFile(p);
            p.toFile().deleteOnExit();
        }

        // ----- 3. configure the remover -----
        // pattern must point to the directory we just created
        String patternStr = tempDir.toAbsolutePath().toString()
                + File.separator + "log-%d{yyyy-MM-dd}.log";
        FileNamePattern fnPattern = new FileNamePattern(patternStr, null);

        // RollingCalendar is required by the current constructor of TimeBasedArchiveRemover
        RollingCalendar rc = new RollingCalendar(fnPattern.getPattern(),
                fnPattern.getTimeZone() != null ? fnPattern.getTimeZone() : TimeZone.getDefault());

        // construct the remover with the required arguments
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnPattern, rc);

        // a dummy context to avoid NPEs inside the remover (it only uses it for logging)
        Context mockContext = Mockito.mock(Context.class);
        remover.setContext(mockContext);

        remover.setMaxHistory(1); // keep only the most recent day

        // totalSizeCap expects a long (bytes); FileSize.valueOf returns a FileSize object
        remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize());

        // ----- 4. invoke clean() with a reference instant of 2023‑01‑03 -----
        Instant now = Instant.parse("2023-01-03T00:00:00Z");
        remover.clean(now);

        // ----- 5. verify the expected files remain / have been deleted -----
        File[] remaining = tempDir.toFile().listFiles();
        assertNotNull("listing of temp directory failed", remaining);
        // we expect exactly two files: 2023‑01‑02 and 2023‑01‑03
        assertEquals("unexpected number of files after cleaning", 2, remaining.length);
        boolean found20230102 = false;
        boolean found20230103 = false;
        for (File f : remaining) {
            String name = f.getName();
            if (name.equals("log-2023-01-02.log")) {
                found20230102 = true;
            } else if (name.equals("log-2023-01-03.log")) {
                found20230103 = true;
            } else {
                fail("unexpected file left after cleaning: " + name);
            }
        }
        assertTrue("log-2023-01-02.log should have been kept", found20230102);
        assertTrue("log-2023-01-03.log should have been kept", found20230103);
    }
}
