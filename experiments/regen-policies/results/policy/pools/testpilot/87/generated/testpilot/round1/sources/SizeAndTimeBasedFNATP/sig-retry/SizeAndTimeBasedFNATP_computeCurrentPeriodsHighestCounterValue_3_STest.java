package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#computeCurrentPeriodsHighestCounterValue(String)}.
 * The test creates a temporary directory with a few files whose names contain a
 * numeric counter. It then invokes the (non‑public) method via reflection and
 * verifies that the internal {@code currentPeriodsHighestCounterValue} field is
 * set to the highest counter found.
 */
public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_STest {

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory with files that contain counters.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("sizeTimeBasedTest");
        try {
            // Files: mylog-20210101-0.txt, mylog-20210101-5.txt, mylog-20210101-3.txt
            Files.createFile(tempDir.resolve("mylog-20210101-0.txt"));
            Files.createFile(tempDir.resolve("mylog-20210101-5.txt"));
            Files.createFile(tempDir.resolve("mylog-20210101-3.txt"));
            // A file that does NOT match the pattern – should be ignored.
            Files.createFile(tempDir.resolve("mylog-20210101-A.txt"));

            // -----------------------------------------------------------------
            // 2. Instantiate the FNATP (no need to start it – we only use the
            //    computeCurrentPeriodsHighestCounterValue method).
            // -----------------------------------------------------------------
            SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
            fnatp.setContext(new ContextBase());

            // -----------------------------------------------------------------
            // 3. Build the stem regex that matches the files created above.
            //    The regex must contain a capturing group for the numeric counter.
            // -----------------------------------------------------------------
            // Example regex:  /tmp/.../mylog-20210101-(\d+)\.txt
            String stemRegex = Pattern.quote(
                    tempDir.toAbsolutePath().toString() + File.separator + "mylog-20210101-")
                    + "(\\d+)\\.txt";

            // -----------------------------------------------------------------
            // 4. Obtain reflective handles for the private method and field.
            // -----------------------------------------------------------------
            Method computeMethod = SizeAndTimeBasedFNATP.class
                    .getDeclaredMethod("computeCurrentPeriodsHighestCounterValue", String.class);
            computeMethod.setAccessible(true);

            Field counterField = SizeAndTimeBasedFNATP.class
                    .getDeclaredField("currentPeriodsHighestCounterValue");
            counterField.setAccessible(true);

            // -----------------------------------------------------------------
            // 5. Invoke the non‑public method via reflection.
            // -----------------------------------------------------------------
            computeMethod.invoke(fnatp, stemRegex);

            // -----------------------------------------------------------------
            // 6. Verify that the highest counter (5) has been recorded.
            // -----------------------------------------------------------------
            int highest = (int) counterField.get(fnatp);
            assertEquals("The highest counter value should be 5", 5, highest);

            // -----------------------------------------------------------------
            // 7. Additional sanity check: when no matching files exist the
            //    counter should stay at its default (0).
            // -----------------------------------------------------------------
            // Delete the matching files.
            Files.deleteIfExists(tempDir.resolve("mylog-20210101-0.txt"));
            Files.deleteIfExists(tempDir.resolve("mylog-20210101-5.txt"));
            Files.deleteIfExists(tempDir.resolve("mylog-20210101-3.txt"));

            // Re‑invoke the method.
            computeMethod.invoke(fnatp, stemRegex);
            int highestAfterDelete = (int) counterField.get(fnatp);
            assertEquals("When no files match, the counter should be reset to 0", 0, highestAfterDelete);
        } finally {
            // Clean up the temporary directory recursively.
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(File::delete);
        }
    }
}
