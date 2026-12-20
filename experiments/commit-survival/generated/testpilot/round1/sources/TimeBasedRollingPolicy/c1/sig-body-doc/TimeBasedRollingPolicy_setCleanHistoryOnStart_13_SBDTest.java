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

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SBDTest {

    @Test
    public void testSetCleanHistoryOnStart() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the flag should be false
        assertFalse("cleanHistoryOnStart should be false by default", policy.isCleanHistoryOnStart());

        // Set the flag to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting to true", policy.isCleanHistoryOnStart());

        // Set the flag back to false and verify
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting to false", policy.isCleanHistoryOnStart());
    }
}
