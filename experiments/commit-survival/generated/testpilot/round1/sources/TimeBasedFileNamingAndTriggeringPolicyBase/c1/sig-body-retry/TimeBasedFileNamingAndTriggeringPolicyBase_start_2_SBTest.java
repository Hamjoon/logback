package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests the {@code start()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_SBTest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of the abstract base class
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {

                    private long dateInCurrentPeriod;

                    @Override
                    public long getCurrentTime() {
                        // use the real system clock – the test does not depend on a fixed time
                        return System.currentTimeMillis();
                    }

                    @Override
                    protected void setDateInCurrentPeriod(long timestamp) {
                        this.dateInCurrentPeriod = timestamp;
                    }

                    @Override
                    protected long computeNextCheck(long timestamp) {
                        // simple next‑check logic: one second later
                        return timestamp + 1000L;
                    }

                    @Override
                    public boolean isTriggeringEvent(Object event) {
                        // not relevant for this test
                        return false;
                    }
                };

        // Minimal context required by the base class
        policy.setContext(new ContextBase());

        // A valid file‑name pattern that contains a date token
        FileNamePattern<Object> fnp = new FileNamePattern<>(
                "log-%d{yyyy-MM-dd}.txt", policy.getContext());
        policy.setFileNamePattern(fnp);

        // Invoke the method under test
        policy.start();

        // The policy should be marked as started
        assertTrue("Policy should be started", policy.isStarted());

        // Verify that the atomicNextCheck field has been set to a positive value
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicLong atomicNextCheck = (AtomicLong) atomicField.get(policy);
        assertThat("atomicNextCheck should be > 0 after start",
                atomicNextCheck.get(), Matchers.greaterThan(0L));

        // Ensure that no error status entries were recorded during start()
        StatusManager sm = policy.getStatusManager();
        boolean hasError = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertThat("No error statuses should be present after successful start",
                hasError, Matchers.is(false));
    }
}
