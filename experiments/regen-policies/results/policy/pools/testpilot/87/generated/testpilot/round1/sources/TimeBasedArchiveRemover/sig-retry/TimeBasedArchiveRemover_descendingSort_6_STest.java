package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. The test creates three temporary files whose
 * names contain dates that match the pattern supplied to the remover. After
 * invoking the method via reflection we verify that the array is sorted in
 * descending order of the dates encoded in the file names.
 */
public class TimeBasedArchiveRemover_descendingSort_6_STest {

    @Test
    public void testDescendingSort() throws Exception {
        // ----- 1. create a temporary directory and three files with date‑based names -----
        Path tempDir = Files.createTempDirectory("tbar_test");
        try {
            // file names follow the pattern "log-YYYY-MM-DD.log"
            File f1 = Files.createFile(tempDir.resolve("log-2023-01-01.log")).toFile();
            File f2 = Files.createFile(tempDir.resolve("log-2023-01-03.log")).toFile();
            File f3 = Files.createFile(tempDir.resolve("log-2023-01-02.log")).toFile();

            // ----- 2. prepare the remover with a matching file name pattern -----
            Context context = new ContextBase();
            FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
            // RollingCalendar constructor expects a FileNamePattern and a (possibly null) TimeBasedFileNamingAndTriggeringPolicy
            RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, null);
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

            // ----- 3. obtain the protected method via reflection -----
            Method descendingSort = TimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            descendingSort.setAccessible(true);

            // ----- 4. create an unsorted array (intentionally out of order) -----
            File[] unsorted = new File[] { f1, f2, f3 }; // 01, 03, 02

            // ----- 5. invoke the method -----
            descendingSort.invoke(remover, unsorted, Instant.now());

            // ----- 6. verify that the array is now sorted descending by the date in the name -----
            // Expected order: 2023‑01‑03, 2023‑01‑02, 2023‑01‑01
            assertEquals("log-2023-01-03.log", unsorted[0].getName());
            assertEquals("log-2023-01-02.log", unsorted[1].getName());
            assertEquals("log-2023-01-01.log", unsorted[2].getName());
        } finally {
            // ----- 7. clean up temporary files and directory -----
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
