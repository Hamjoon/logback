package ch.qos.logback.core.rolling.helper;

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
        // ----- set‑up a temporary directory with a few files whose names contain counters -----
        Path tempDirPath = Files.createTempDirectory("ffu_test");
        File tempDir = tempDirPath.toFile();
        tempDir.deleteOnExit();

        // create files with counters 5, 10 and 3
        File f5 = new File(tempDir, "logfile.5.log");
        File f10 = new File(tempDir, "logfile.10.log");
        File f3 = new File(tempDir, "logfile.3.log");

        // actually create the files on disk
        assertTrue(f5.createNewFile());
        assertTrue(f10.createNewFile());
        assertTrue(f3.createNewFile());

        // ensure they are removed after the test
        f5.deleteOnExit();
        f10.deleteOnExit();
        f3.deleteOnExit();

        // ----- exercise the method under test -----
        File[] matchingFiles = tempDir.listFiles(); // should contain the three files above
        String stemRegex = "logfile\\.(\\d+)\\.log";

        int highest = FileFilterUtil.findHighestCounter(matchingFiles, stemRegex);

        // ----- verify the expected result -----
        assertEquals("The highest counter should be 10", 10, highest);

        // ----- also verify the behaviour for an empty array -----
        int highestEmpty = FileFilterUtil.findHighestCounter(new File[0], stemRegex);
        assertEquals("Empty array should yield Integer.MIN_VALUE", Integer.MIN_VALUE, highestEmpty);
    }
}
