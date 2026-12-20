package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_STest {

    @Test
    public void testCapTotalSize() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        File tempDir = Files.createTempDirectory("tbar_test").toFile();
        tempDir.deleteOnExit();

        // two dates: older and newer
        LocalDate olderDate = LocalDate.now().minusDays(2);
        LocalDate newerDate = LocalDate.now().minusDays(1);
        String olderFileName = String.format("log-%s.log", olderDate);
        String newerFileName = String.format("log-%s.log", newerDate);

        File olderFile = new File(tempDir, olderFileName);
        File newerFile = new File(tempDir, newerFileName);

        // write 100 bytes to each file
        byte[] payload = new byte[100];
        try (FileOutputStream fos = new FileOutputStream(olderFile)) {
            fos.write(payload);
        }
        try (FileOutputStream fos = new FileOutputStream(newerFile)) {
            fos.write(payload);
        }

        // make sure the older file is really older (modify timestamps)
        long now = System.currentTimeMillis();
        olderFile.setLastModified(now - 48_000_000L); // ~13.3 hours older
        newerFile.setLastModified(now - 24_000_000L); // ~6.6 hours older

        // ----- build the remover with the proper constructor -----------------
        // pattern that matches the files we just created
        String pattern = new File(tempDir, "log-%d{yyyy-MM-dd}.log").getAbsolutePath();

        // FileNamePattern and RollingCalendar are required by the constructor
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, null);
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, TimeZone.getDefault());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        Context mockContext = Mockito.mock(Context.class);
        remover.setContext(mockContext);

        // total size cap = 150 bytes (so one of the two 100‑byte files must be removed)
        remover.setTotalSizeCap(150L);

        // ----- act -----------------------------------------------------------
        remover.capTotalSize(Instant.now());

        // ----- assert --------------------------------------------------------
        // the older file should have been deleted, the newer one kept
        assertFalse("Older file should be removed to satisfy total size cap", olderFile.exists());
        assertTrue("Newer file should remain after capping total size", newerFile.exists());

        // clean up
        newerFile.delete();
        tempDir.delete();
    }
}
