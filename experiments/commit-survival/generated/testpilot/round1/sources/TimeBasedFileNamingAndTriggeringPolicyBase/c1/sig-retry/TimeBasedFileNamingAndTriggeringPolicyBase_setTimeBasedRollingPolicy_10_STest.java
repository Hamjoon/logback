package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_STest {

    /**
     * Minimal concrete implementation of the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} so that we can
     * instantiate it in the test. All abstract methods are given trivial
     * implementations that are sufficient for the purpose of this unit test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setParent(RollingPolicyBase parent) {
            // no‑op for test
        }

        @Override
        public FileNamePattern getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        @Override
        public boolean isStarted() {
            // Pretend the policy is started – not relevant for this test
            return true;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a Context that will be returned by the rolling policy
        Context mockContext = Mockito.mock(Context.class);

        // mock a TimeBasedRollingPolicy and stub getContext()
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = (TimeBasedRollingPolicy<Object>) Mockito.mock(TimeBasedRollingPolicy.class);
        Mockito.when(mockTbrp.getContext()).thenReturn(mockContext);

        // concrete (non‑abstract) implementation of the base class
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy = new TestPolicy();

        // ----- act -----------------------------------------------------------
        policy.setTimeBasedRollingPolicy(mockTbrp);

        // ----- assert ---------------------------------------------------------
        // 1. the policy's Context should be the same instance supplied by the mock rolling policy
        assertSame("Context should be delegated from the TimeBasedRollingPolicy",
                mockContext, policy.getContext());

        // 2. the protected field 'tbrp' must hold the exact mock instance we passed
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        Object fieldValue = tbrpField.get(policy);
        assertSame("Internal tbrp field must reference the supplied rolling policy",
                mockTbrp, fieldValue);
    }
}
