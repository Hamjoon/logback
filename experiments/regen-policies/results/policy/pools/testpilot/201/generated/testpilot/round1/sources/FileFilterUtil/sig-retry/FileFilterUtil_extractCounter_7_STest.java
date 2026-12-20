package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class FileFilterUtil_extractCounter_7_STest {

    /**
     * Verify that a filename which follows the expected pattern yields the correct
     * counter value. The {@code stemRegex} must match the *entire* filename and
     * contain a capturing group for the numeric counter.
     */
    @Test
    public void testExtractCounterWhenPatternMatches() {
        // filename: mylog-2021-01-01-001.txt
        File fileWithCounter = new File("mylog-2021-01-01-001.txt");

        // The regex matches the whole name and captures the counter (001) in group 1.
        // The trailing ".txt" is part of the pattern because the method expects a full match.
        String stemRegex = "mylog-\\d{4}-\\d{2}-\\d{2}-(\\d+)\\.txt";

        int counter = FileFilterUtil.extractCounter(fileWithCounter, stemRegex);
        // "001" should be parsed as integer 1
        assertEquals("Counter should be extracted and parsed correctly", 1, counter);
    }

    /**
     * Verify that a filename which does NOT conform to the supplied pattern causes
     * an {@link IllegalStateException}. The original test expected a return value
     * of -1, but the current Logback implementation throws an exception when the
     * regex does not match.
     */
    @Test
    public void testExtractCounterWhenPatternDoesNotMatch() {
        File fileWithoutCounter = new File("mylog.txt");
        String stemRegex = "mylog-\\d{4}-\\d{2}-\\d{2}-(\\d+)\\.txt";

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> FileFilterUtil.extractCounter(fileWithoutCounter, stemRegex)
        );

        assertTrue("Exception message should contain the regex and filename",
                thrown.getMessage().contains(stemRegex) && thrown.getMessage().contains(fileWithoutCounter.getName()));
    }
}
