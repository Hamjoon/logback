package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanPeriod_4_STest {

    @Test
    public void testCleanPeriod() throws IOException {
        // ----- set up a temporary directory -----
        File tempDir = Files.createTempDirectory("tbar_test").toFile();
        try {
            // ----- create a file name pattern that includes the directory -----
            // pattern: <tempDir>/test-%d{yyyy-MM-dd}.log
            String pattern = new File(tempDir, "test-%d{yyyy-MM-dd}.log").getAbsolutePath();
            FileNamePattern fnp = new FileNamePattern(pattern, new ContextBase());

            // ----- create a RollingCalendar that matches the pattern -----
            // the date pattern part is the part inside %d{...}
            RollingCalendar rc = new RollingCalendar(fnp, "yyyy-MM-dd");

            // ----- instantiate the remover with the required constructor -----
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
            remover.setContext(new ContextBase());
            // keep only the most recent period (i.e. maxHistory = 1)
            remover.setMaxHistory(1);
            // we do not care about totalSizeCap for this test
            // (the default is Long.MAX_VALUE, which is fine)

            // ----- create two files: one for today and one for yesterday -----
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    .withZone(ZoneId.systemDefault());

            // today
            String todayStr = fmt.format(Instant.now());
            File todayFile = new File(tempDir, "test-" + todayStr + ".log");
            assertTrue("today file should be created", todayFile.createNewFile());

            // yesterday
            String yesterdayStr = fmt.format(Instant.now().minusSeconds(24 * 60 * 60));
            File yesterdayFile = new File(tempDir, "test-" + yesterdayStr + ".log");
            assertTrue("yesterday file should be created", yesterdayFile.createNewFile());

            // sanity check: both files exist before cleaning
            assertTrue("today file must exist before clean", todayFile.exists());
            assertTrue("yesterday file must exist before clean", yesterdayFile.exists());

            // ----- invoke cleanPeriod with the current instant -----
            remover.cleanPeriod(Instant.now());

            // ----- verify that yesterday's file has been removed, today remains -----
            assertFalse("yesterday file should be deleted by cleanPeriod", yesterdayFile.exists());
            assertTrue("today file should still exist after cleanPeriod", todayFile.exists());

        } finally {
            // ----- clean up the temporary directory -----
            // delete any remaining files and the directory itself
            if (tempDir != null && tempDir.isDirectory()) {
                File[] files = tempDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        f.delete();
                    }
                }
                tempDir.delete();
            }
        }
    }
}
