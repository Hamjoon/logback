package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_STest {

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws IOException, ReflectiveOperationException {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will hold the rolling files.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test-");
        File dir = tempDir.toFile();
        dir.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Choose a fixed date so that the generated file names are
        //    predictable.  We'll use 2023‑01‑01 (UTC).
        // -----------------------------------------------------------------
        ZonedDateTime fixedDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        long fixedEpochMillis = fixedDate.toInstant().toEpochMilli();

        // -----------------------------------------------------------------
        // 3. Build a file‑name pattern that points into the temporary directory.
        //    The pattern is: <tempDir>/test-%d{yyyy-MM-dd}.%i.log
        // -----------------------------------------------------------------
        String patternStr = new File(dir, "test-%d{yyyy-MM-dd}.%i.log").getAbsolutePath();
        ContextBase context = new ContextBase();
        // The constructor of FileNamePattern is still needed for the pattern object,
        // but the FNATP we use now expects the *raw* pattern string.
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, context);

        // -----------------------------------------------------------------
        // 4. Create a SizeAndTimeBasedFNATP instance and initialise it.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(context);
        // In newer Logback versions the method accepts a String, not a FileNamePattern.
        fnatp.setFileNamePattern(patternStr);
        fnatp.setMaxFileSize(FileSize.valueOf("10MB")); // any non‑zero value
        fnatp.setCurrentTime(fixedEpochMillis);
        fnatp.start(); // initialise internal state (does NOT call computeCurrentPeriodsHighestCounterValue)

        // -----------------------------------------------------------------
        // 5. Create three files that belong to the *current* period:
        //    test-2023-01-01.0.log
        //    test-2023-01-01.1.log
        //    test-2023-01-01.2.log
        // -----------------------------------------------------------------
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String datePart = fixedDate.format(dateFormatter);
        for (int i = 0; i <= 2; i++) {
            File f = new File(dir, "test-" + datePart + "." + i + ".log");
            assertTrue("Failed to create test file " + f, f.createNewFile());
            f.deleteOnExit();
        }

        // -----------------------------------------------------------------
        // 6. Invoke the method under test.  The FNATP now expects the raw
        //    pattern string.
        // -----------------------------------------------------------------
        fnatp.computeCurrentPeriodsHighestCounterValue(patternStr);

        // -----------------------------------------------------------------
        // 7. Verify that the internal counter reflects the highest existing
        //    file (i.e. 2).  The field is private, so we obtain it via reflection.
        // -----------------------------------------------------------------
        Field counterField = SizeAndTimeBasedFNATP.class
                .getDeclaredField("currentPeriodsHighestCounterValue");
        counterField.setAccessible(true);
        int highest = (int) counterField.get(fnatp);

        assertEquals("The highest counter value for the current period should be 2",
                2, highest);

        // -----------------------------------------------------------------
        // 8. Clean up – delete the temporary directory recursively.
        // -----------------------------------------------------------------
        for (File child : dir.listFiles()) {
            child.delete();
        }
        dir.delete();
    }
}
