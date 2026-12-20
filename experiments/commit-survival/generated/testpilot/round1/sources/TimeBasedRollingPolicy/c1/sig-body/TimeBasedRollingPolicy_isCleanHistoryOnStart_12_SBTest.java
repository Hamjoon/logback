package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimeBasedRollingPolicy_isCleanHistoryOnStart_12_SBTest {

    @Test
    public void testIsCleanHistoryOnStart() {
        // Create a TimeBasedRollingPolicy instance for a generic type (String in this case)
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        // By default the cleanHistoryOnStart flag should be false
        assertFalse("Default cleanHistoryOnStart should be false", policy.isCleanHistoryOnStart());

        // Set the flag to true and verify the getter reflects the change
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting it", policy.isCleanHistoryOnStart());

        // Reset the flag to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after resetting it", policy.isCleanHistoryOnStart());
    }
}
