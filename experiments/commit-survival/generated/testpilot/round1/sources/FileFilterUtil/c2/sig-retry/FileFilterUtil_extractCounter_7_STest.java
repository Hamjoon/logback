package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 *
 * The method extracts the numeric counter from a file name according to a
 * supplied regular‑expression pattern. The pattern must contain a capturing
 * group that represents the counter. If the pattern does not match, the method
 * throws an {@link IllegalStateException} (as per the current implementation).
 */
public class FileFilterUtil_extractCounter_7_STest {

    /**
     * Verifies that a matching file name yields the expected counter value.
     */
    @Test
    public void testExtractCounter_Matching() {
        // File name contains a numeric counter that should be extracted.
        File matchingFile = new File("test-123.txt");
        // The stem regex contains a single capturing group for the counter.
        String stemRegex = "test-(\\d+)\\.txt";

        int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        assertEquals("The extracted counter should be 123", 123, counter);
    }

    /**
     * Verifies that a non‑matching file name causes an IllegalStateException.
     */
    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NonMatching() {
        // File name does not satisfy the supplied regex.
        File nonMatchingFile = new File("unrelated-name.log");
        // The same regex as before – it will not match the file name.
        String stemRegex = "test-(\\d+)\\.txt";

        // This call is expected to throw IllegalStateException.
        FileFilterUtil.extractCounter(nonMatchingFile, stemRegex);
    }
}
