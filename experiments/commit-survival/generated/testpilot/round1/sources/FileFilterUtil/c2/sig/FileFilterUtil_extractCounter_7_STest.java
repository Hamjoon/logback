package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 *
 * The method extracts the numeric counter from a file name according to a
 * supplied regular‑expression pattern. The pattern must contain a capturing
 * group that represents the counter. If the pattern does not match, the method
 * returns {@code -1}.
 */
public class FileFilterUtil_extractCounter_7_STest {

    @Test
    public void testExtractCounter() {
        // --- matching case ----------------------------------------------------
        // File name contains a numeric counter that should be extracted.
        File matchingFile = new File("test-123.txt");
        // The stem regex contains a single capturing group for the counter.
        String stemRegex = "test-(\\d+)\\.txt";

        int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        assertEquals("The extracted counter should be 123", 123, counter);

        // --- non‑matching case ------------------------------------------------
        // File name does not satisfy the supplied regex; method should return -1.
        File nonMatchingFile = new File("unrelated-name.log");
        int noCounter = FileFilterUtil.extractCounter(nonMatchingFile, stemRegex);
        assertEquals("When the pattern does not match, -1 should be returned", -1, noCounter);
    }
}
