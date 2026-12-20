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
        // --------- happy path: regex matches and counter is extracted ----------
        File matchingFile = new File("app.log.123");
        // regex: any characters, a dot, then capture one or more digits at the end
        int extracted = FileFilterUtil.extractCounter(matchingFile, ".*\\.(\\d+)");
        assertEquals("The extracted counter should be 123", 123, extracted);

        // --------- error path: regex does NOT match the file name ----------
        File nonMatchingFile = new File("app.log");
        try {
            FileFilterUtil.extractCounter(nonMatchingFile, ".*\\.(\\d+)");
            fail("Expected IllegalStateException because the regex does not match the file name");
        } catch (IllegalStateException e) {
            // Verify that the exception message mentions both the regex and the file name
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("regex [.*\\.(\\d+)]"),
                            Matchers.containsString("match [app.log]")
                    ));
        }
    }
}
