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
        // ---- Successful extraction ----
        File goodFile = new File("logfile.42.log");
        String goodRegex = "logfile\\.(\\d+)\\.log";
        int extracted = FileFilterUtil.extractCounter(goodFile, goodRegex);
        assertEquals("Counter should be parsed correctly", 42, extracted);

        // ---- Failure when the filename does not match the regex ----
        File badFile = new File("logfile.log"); // no numeric part
        String badRegex = "logfile\\.(\\d+)\\.log";
        try {
            FileFilterUtil.extractCounter(badFile, badRegex);
            fail("Expected IllegalStateException because the regex does not match the filename");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("regex"),
                            Matchers.containsString("should match"),
                            Matchers.containsString(badFile.getName())
                    ));
        }
    }
}
