package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link FixedWindowRollingPolicy#start()}.
 * The test covers the normal start path, the max/min index correction
 * and the error path when the file name pattern is not set.
 */
public class FixedWindowRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Normal start – all required properties are set correctly.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
        policy.setFileNamePattern("log.%i.txt");   // valid pattern with integer token
        policy.setMinIndex(1);
        policy.setMaxIndex(5);
        policy.setFile("log.txt");                 // parent raw file property
        policy.start();

        assertTrue("Policy should be started", policy.isStarted());
        // maxIndex should stay unchanged because it is >= minIndex and within window size
        assertEquals("maxIndex should remain 5", 5, policy.getMaxIndex());

        // -----------------------------------------------------------------
        // 2) maxIndex < minIndex – start() should correct maxIndex to minIndex.
        // -----------------------------------------------------------------
        FixedWindowRollingPolicy policy2 = new FixedWindowRollingPolicy();
        policy2.setContext(context);
        policy2.setFileNamePattern("log.%i.txt");
        policy2.setMinIndex(3);
        policy2.setMaxIndex(1);                    // deliberately wrong
        policy2.setFile("log.txt");
        policy2.start();

        assertTrue("Policy2 should be started after correction", policy2.isStarted());
        assertEquals("maxIndex should be corrected to minIndex (3)", 3, policy2.getMaxIndex());

        // -----------------------------------------------------------------
        // 3) Missing fileNamePattern – start() must throw IllegalStateException.
        // -----------------------------------------------------------------
        FixedWindowRollingPolicy policy3 = new FixedWindowRollingPolicy();
        policy3.setContext(context);
        policy3.setFile("log.txt");                // file is set, but pattern is not
        try {
            policy3.start();
            fail("Expected IllegalStateException because fileNamePattern is not set");
        } catch (IllegalStateException e) {
            // The message should contain the constant used in the implementation.
            assertThat(e.getMessage(), containsString(CoreConstants.FNP_NOT_SET));
        }
    }
}
