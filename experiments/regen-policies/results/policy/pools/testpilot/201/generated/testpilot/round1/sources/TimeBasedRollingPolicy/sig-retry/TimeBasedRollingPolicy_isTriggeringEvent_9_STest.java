package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicyBase;

/**
 * Verifies that {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)} returns {@code false}
 * when the supplied {@code activeFile} argument is {@code null}.  The test supplies a minimal
 * stub implementation of {@link TimeBasedFileNamingAndTriggeringPolicy} so that the rolling policy
 * can be started without throwing a {@link NullPointerException}.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent_withNullActiveFile_returnsFalse() {
        // Create the rolling policy instance.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal stub for the required TimeBasedFileNamingAndTriggeringPolicy.
        // It never triggers a rollover and provides the abstract methods required by the base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> stubPolicy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    @Override
                    public boolean isTriggeringEvent(File file, Object event) {
                        // The stub never triggers a rollover.
                        return false;
                    }

                    @Override
                    public String getCurrentPeriodsFileNamePattern() {
                        return null;
                    }

                    @Override
                    public String getCurrentPeriodsFileNamePatternWithoutCompaction() {
                        return null;
                    }

                    @Override
                    public String getElapsedPeriodsFileNamePattern() {
                        return null;
                    }
                };

        // Wire the stub into the rolling policy and start it.
        policy.setContext(new ContextBase());
        policy.setTimeBasedFileNamingAndTriggeringPolicy(stubPolicy);
        policy.start();

        // According to the contract, a null activeFile should never trigger a rollover.
        boolean result = policy.isTriggeringEvent(null, null);

        // Verify that the method returns false for a null activeFile.
        assertFalse("isTriggeringEvent should return false when activeFile is null", result);
    }
}
