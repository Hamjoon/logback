package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCurrentPeriodsFileNameWithoutCompressionSuffix_7_STest {

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Create the policy instance (generic type is not used in this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Minimal context required for start()
        fnatp.setContext(new ContextBase());

        // Use a simple pattern that contains only the index placeholder and a compression suffix.
        // The FileNamePattern constructor takes the pattern string and an optional regex (null here).
        FileNamePattern pattern = new FileNamePattern("test-%i.log.gz", null);
        fnatp.setFileNamePattern(pattern);

        // Size is required for the policy to start; the actual value is irrelevant for this test.
        fnatp.setMaxFileSize(new FileSize(10L));

        // Start the policy – this will initialise internal helpers (e.g., compression mode)
        fnatp.start();

        // The method under test should return the file name for the current period
        // without the compression suffix. For the first period the index is 0.
        String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Expected: pattern with %i replaced by 0 and the ".gz" suffix stripped.
        assertEquals("test-0.log", result);
    }
}
