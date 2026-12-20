package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Instant;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a temporary empty directory that will be used by the
        //     SizeAndTimeBasedArchiveRemover instance.
        // -----------------------------------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "SizeAndTimeBasedArchiveRemoverTest_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdirs());

        try {
            // -----------------------------------------------------------------
            // 2️⃣  Build a FileNamePattern that points to the temporary directory.
            //     The pattern does not need to match any real files for this test.
            // -----------------------------------------------------------------
            String patternStr = tempDir.getAbsolutePath() + File.separator + "log-%d{yyyy-MM-dd}.%i.log";
            FileNamePattern fileNamePattern = new FileNamePattern(patternStr, new ContextBase());

            // -----------------------------------------------------------------
            // 3️⃣  Initialise the RollingCalendar – it is required by the
            //     SizeAndTimeBasedArchiveRemover constructor.
            // -----------------------------------------------------------------
            RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, new ContextBase());

            // -----------------------------------------------------------------
            // 4️⃣  Create the remover using the constructor that the current
            //     Logback version expects (FileNamePattern, RollingCalendar).
            // -----------------------------------------------------------------
            SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern,
                    rollingCalendar);

            // -----------------------------------------------------------------
            // 5️⃣  Access the protected getFilesInPeriod(Instant) method via
            //     reflection.
            // -----------------------------------------------------------------
            Method getFilesInPeriod = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("getFilesInPeriod", Instant.class);
            getFilesInPeriod.setAccessible(true);

            // -----------------------------------------------------------------
            // 6️⃣  Invoke the method with the current instant.
            // -----------------------------------------------------------------
            File[] result = (File[]) getFilesInPeriod.invoke(remover, Instant.now());

            // -----------------------------------------------------------------
            // 7️⃣  Verify that an empty directory yields an empty (non‑null) array.
            // -----------------------------------------------------------------
            assertNotNull("Result should not be null", result);
            assertEquals("Empty directory should yield zero files", 0, result.length);
        } finally {
            // -----------------------------------------------------------------
            // 8️⃣  Clean up the temporary directory.
            // -----------------------------------------------------------------
            if (tempDir.exists()) {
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
