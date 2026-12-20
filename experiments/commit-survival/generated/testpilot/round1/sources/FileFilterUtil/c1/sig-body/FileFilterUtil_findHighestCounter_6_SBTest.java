package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

public class FileFilterUtil_findHighestCounter_6_SBTest {

    @Test
    public void testFindHighestCounter() throws IOException {
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("FileFilterUtilTest");
        try {
            // Files that match the stem regex "logfile\.(\d+)\.txt"
            File f1 = Files.createFile(tempDir.resolve("logfile.3.txt")).toFile();
            File f2 = Files.createFile(tempDir.resolve("logfile.7.txt")).toFile();
            File f3 = Files.createFile(tempDir.resolve("logfile.2.txt")).toFile();

            // A file that does NOT match the regex – it should be ignored by the algorithm
            File nonMatching = Files.createFile(tempDir.resolve("otherfile.txt")).toFile();

            File[] fileArray = new File[] { f1, f2, f3, nonMatching };

            // The regex contains a capturing group for the numeric counter
            String stemRegex = "logfile\\.(\\d+)\\.txt";

            int highest = FileFilterUtil.findHighestCounter(fileArray, stemRegex);

            // The highest counter among the matching files is 7
            assertEquals(7, highest);

            // Also verify behaviour when the array is empty – should return Integer.MIN_VALUE
            int emptyResult = FileFilterUtil.findHighestCounter(new File[0], stemRegex);
            assertEquals(Integer.MIN_VALUE, emptyResult);
        } finally {
            // Clean up the temporary files and directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
