package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // 1) Normal start – verify that maxIndex < minIndex is corrected
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        policy.setContext(context);
        // a valid pattern containing an integer token
        policy.setFileNamePattern("test.%i.log");
        // the parent appender must have set the raw file property
        policy.setParentRawFileProperty("test.log");
        // deliberately set maxIndex smaller than minIndex
        policy.setMinIndex(5);
        policy.setMaxIndex(3);
        // use no compression (default) – the API expects a String
        policy.setCompressionMode(CompressionMode.NONE.toString());

        policy.start();

        // after start the policy must have corrected maxIndex to equal minIndex
        assertEquals("maxIndex should be adjusted to minIndex when it is smaller",
                policy.getMinIndex(), policy.getMaxIndex());

        // a WARN status about the correction must have been recorded
        boolean warnFound = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("MaxIndex (" + 3 + ") cannot be smaller than MinIndex (" + 5 + ")"));
        assertTrue("Expected a WARN status about maxIndex being smaller than minIndex", warnFound);

        policy.stop();

        // ------------------------------------------------------------
        // 2) Failure when fileNamePattern is not set – IllegalStateException
        // ------------------------------------------------------------
        FixedWindowRollingPolicy policyNoPattern = new FixedWindowRollingPolicy();
        policyNoPattern.setContext(new ContextBase());
        // the raw file property is still required
        policyNoPattern.setParentRawFileProperty("test.log");

        try {
            policyNoPattern.start();
            fail("Expected IllegalStateException because fileNamePattern is not set");
        } catch (IllegalStateException e) {
            // the message must contain the constant defined in FixedWindowRollingPolicy
            assertTrue("Exception message should contain FNP_NOT_SET constant",
                    e.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
        }
    }
}
