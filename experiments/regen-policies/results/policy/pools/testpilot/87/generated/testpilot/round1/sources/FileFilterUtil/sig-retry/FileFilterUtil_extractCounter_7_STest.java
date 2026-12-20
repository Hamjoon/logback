package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 *
 * The test covers:
 * <ul>
 *   <li>Successful extraction of a numeric counter when the file name matches the supplied regex.</li>
 *   <li>Throwing {@link IllegalStateException} when the file name does not match the regex.</li>
 *   <li>Returning {@code -1} when the supplied {@code File} reference is {@code null}.</li>
 * </ul>
 */
public class FileFilterUtil_extractCounter_7_STest {

    @Test
    public void testExtractCounter_MatchingFile() {
        // Matching case – the regex captures a numeric group.
        File matchingFile = new File("log-2023.txt");
        String stemRegex = "log-(\\d+)\\.txt";
        int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        assertEquals("Counter should be extracted as 2023", 2023, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NonMatchingFile() {
        // Non‑matching case – the file name does not satisfy the regex.
        // According to the implementation, this should throw IllegalStateException.
        File nonMatchingFile = new File("log.txt");
        String stemRegex = "log-(\\d+)\\.txt";
        FileFilterUtil.extractCounter(nonMatchingFile, stemRegex);
    }

    @Test
    public void testExtractCounter_NullFile() {
        // Null file – method should gracefully handle a null argument and return -1.
        String stemRegex = "log-(\\d+)\\.txt";
        int nullFileCounter = FileFilterUtil.extractCounter(null, stemRegex);
        assertEquals("Null file should yield -1", -1, nullFileCounter);
    }
}
