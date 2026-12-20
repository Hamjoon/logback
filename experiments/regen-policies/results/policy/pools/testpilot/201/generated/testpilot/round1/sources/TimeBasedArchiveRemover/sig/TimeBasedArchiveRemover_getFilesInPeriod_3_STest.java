package ch.qos.logback.core.rolling.helper;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link TimeBasedArchiveRemover}. The test creates a temporary directory with
 * three log files that follow a simple date‑based naming pattern and verifies
 * that only the file belonging to the requested period is returned.
 */
public class TimeBasedArchiveRemover_getFilesInPeriod_3_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory containing three files:
        //    log-2023-01-01.txt, log-2023-01-02.txt, log-2023-01-03.txt
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar_test");
        Files.createFile(tempDir.resolve("log-2023-01-01.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-02.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-03.txt"));

        // -----------------------------------------------------------------
        // 2. Initialise the remover with a pattern that points to the temp
        //    directory and uses a day‑level date token.
        // -----------------------------------------------------------------
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(new ContextBase());

        // pattern: <tempDir>/log-%d{yyyy-MM-dd}.txt
        String pattern = tempDir.toAbsolutePath().toString() + File.separator + "log-%d{yyyy-MM-dd}.txt";
        remover.setFileNamePattern(pattern);   // public API that prepares the internal DateTokenConverter

        // -----------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // -----------------------------------------------------------------
        Method getFilesInPeriod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        getFilesInPeriod.setAccessible(true);

        // Instant representing the start of 2023‑01‑02 (UTC)
        Instant instantOfPeriod = LocalDate.of(2023, 1, 2)
                .atStartOfDay(ZoneOffset.UTC).toInstant();

        File[] files = (File[]) getFilesInPeriod.invoke(remover, instantOfPeriod);

        // -----------------------------------------------------------------
        // 4. Verify that only the file for 2023‑01‑02 is returned.
        // -----------------------------------------------------------------
        assertNotNull("Resulting file array must not be null", files);
        assertEquals("Exactly one file should match the requested period", 1, files.length);
        assertEquals("log-2023-01-02.txt", files[0].getName());

        // -----------------------------------------------------------------
        // 5. Clean up temporary files.
        // -----------------------------------------------------------------
        for (File f : tempDir.toFile().listFiles()) {
            f.delete();
        }
        tempDir.toFile().delete();
    }
}
