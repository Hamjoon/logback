package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

public class FileFilterUtil_extractCounter_7_SBTest {

    @Test
    public void testExtractCounter() {
        // ----- happy path ----------------------------------------------------
        // File name that matches the regex and contains a numeric counter
        File matchingFile = new File("app.log.123.txt");
        String stemRegex = ".*\\.(\\d+)\\.txt";

        int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        assertEquals("The extracted counter should be 123", 123, counter);

        // ----- error path ----------------------------------------------------
        // File name that does NOT match the regex – should throw IllegalStateException
        File nonMatchingFile = new File("app.log.txt");
        try {
            FileFilterUtil.extractCounter(nonMatchingFile, stemRegex);
            fail("Expected IllegalStateException because the file name does not match the regex");
        } catch (IllegalStateException e) {
            // Verify that the exception message mentions the regex and the offending file name
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("regex [" + stemRegex + "]"),
                            Matchers.containsString("should match [" + nonMatchingFile.getName() + "]")
                    ));
        }
    }
}
