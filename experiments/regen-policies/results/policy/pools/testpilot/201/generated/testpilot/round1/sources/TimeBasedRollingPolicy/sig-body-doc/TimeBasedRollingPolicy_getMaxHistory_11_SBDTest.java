package ch.qos.logback.core.rolling;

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
 * Unit test for {@link TimeBasedRollingPolicy#getMaxHistory()}.
 */
public class TimeBasedRollingPolicy_getMaxHistory_11_SBDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a fresh instance – no need to start it for this getter.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. Verify the default value (Logback uses 0 to indicate “no limit”).
        assertEquals("Default maxHistory should be 0 (no limit)", 0, policy.getMaxHistory());

        // 2. Set a custom maxHistory and verify the getter reflects it.
        int expected = 7;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should reflect the value set via setMaxHistory", expected, policy.getMaxHistory());

        // 3. Edge case: setting a negative value should be stored as‑is (the policy does not
        //    enforce validation in the setter; validation occurs later during start()).
        int negative = -3;
        policy.setMaxHistory(negative);
        assertEquals("maxHistory should retain a negative value when set directly", negative, policy.getMaxHistory());
    }
}
