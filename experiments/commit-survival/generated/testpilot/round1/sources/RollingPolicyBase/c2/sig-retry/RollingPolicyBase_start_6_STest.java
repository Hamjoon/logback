package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#start()}.
 */
public class RollingPolicyBase_start_6_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} required for testing.
     * Only the abstract methods that are not used by {@code start()} are stubbed.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // no‑op for test
        }

        // --------------------------------------------------------------------
        // The following abstract methods are required by RollingPolicyBase.
        // They are not exercised by the start() logic, so simple stubs are
        // sufficient for the test.
        // --------------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // 1. Successful start when a valid file name pattern is supplied.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestRollingPolicy successPolicy = new TestRollingPolicy();
        successPolicy.setContext(mockContext);
        successPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log"); // valid pattern
        successPolicy.start();

        assertTrue("Policy should be started when a file name pattern is set",
                successPolicy.isStarted());

        // --------------------------------------------------------------------
        // 2. Unsuccessful start when no file name pattern is supplied.
        //    Verify that an error is logged via addError and the policy is not started.
        // --------------------------------------------------------------------
        TestRollingPolicy failPolicy = Mockito.spy(new TestRollingPolicy());
        failPolicy.setContext(mockContext);
        // deliberately do NOT set a file name pattern
        failPolicy.start();

        // verify that addError was invoked with a message mentioning the missing pattern
        Mockito.verify(failPolicy).addError(Mockito.matches(".*File name pattern.*"));
        assertFalse("Policy must not be started when the file name pattern is missing",
                failPolicy.isStarted());
    }
}
