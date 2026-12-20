package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#findHighestCounter(File[], String)}.
 */
public class FileFilterUtil_findHighestCounter_6_SBTest {

    @Test
    public void testFindHighestCounter() throws IOException {
        // -------------------------------------------------
        // 1) Normal case – several files with numeric counters
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("logback-test-");
        // ensure the temporary files are removed after the JVM exits
        tempDir.toFile().deleteOnExit();

        File f1 = Files.createFile(tempDir.resolve("test-1.log")).toFile();
        File f2 = Files.createFile(tempDir.resolve("test-5.log")).toFile();
        File f3 = Files.createFile(tempDir.resolve("test-3.log")).toFile();

        // mark files for deletion on exit (good practice for CI environments)
        f1.deleteOnExit();
        f2.deleteOnExit();
        f3.deleteOnExit();

        File[] files = new File[] { f1, f2, f3 };
        int highest = FileFilterUtil.findHighestCounter(files, "test-(\\d+)\\.log");
        assertEquals("The highest counter should be 5", 5, highest);

        // -------------------------------------------------
        // 2) Edge case – empty array should return Integer.MIN_VALUE
        // -------------------------------------------------
        int emptyResult = FileFilterUtil.findHighestCounter(new File[0], "test-(\\d+)\\.log");
        assertEquals("Empty array should yield Integer.MIN_VALUE", Integer.MIN_VALUE, emptyResult);
    }
}
