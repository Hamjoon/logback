package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 *
 * The test covers:
 * <ul>
 *   <li>Successful extraction of a numeric counter when the file name matches the supplied regex.</li>
 *   <li>Returning {@code -1} when the file name does not match the regex.</li>
 *   <li>Returning {@code -1} when the supplied {@code File} reference is {@code null}.</li>
 * </ul>
 */
public class FileFilterUtil_extractCounter_7_STest {

    @Test
    public void testExtractCounter() {
        // 1. Matching case – the regex captures a numeric group.
        File matchingFile = new File("log-2023.txt");
        String stemRegex = "log-(\\d+)\\.txt";
        int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        assertEquals("Counter should be extracted as 2023", 2023, counter);

        // 2. Non‑matching case – the file name does not satisfy the regex.
        File nonMatchingFile = new File("log.txt");
        int nonMatchCounter = FileFilterUtil.extractCounter(nonMatchingFile, stemRegex);
        assertEquals("Non‑matching file should yield -1", -1, nonMatchCounter);

        // 3. Null file – method should gracefully handle a null argument.
        int nullFileCounter = FileFilterUtil.extractCounter(null, stemRegex);
        assertEquals("Null file should yield -1", -1, nullFileCounter);
    }
}
