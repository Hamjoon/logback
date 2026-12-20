package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_SBTest {

    /**
     * Tests {@code DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, E)} for both
     * the triggering and non‑triggering branches.  The policy is subclassed so that the current
     * time and the next‑check calculation can be controlled deterministically.  All private fields
     * that the method touches are set via reflection, and a minimal {@link TimeBasedRollingPolicy}
     * with a stubbed {@link FileNamePattern} is injected to avoid {@code NullPointerException}.
     */
    @Test
    public void testIsTriggeringEvent() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a controllable policy subclass
        // --------------------------------------------------------------------
        class ControllablePolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
            private long forcedCurrentTime;

            /** Allows the test to dictate the value returned by {@link #getCurrentTime()}. */
            public void setCurrentTime(long time) {
                this.forcedCurrentTime = time;
            }

            /** Overrides the public method in the super‑class. */
            @Override
            public long getCurrentTime() {
                return forcedCurrentTime;
            }

            /** Deterministic next‑check: current time + 1 000 ms. */
            @Override
            public long computeNextCheck(long currentTime) {
                return currentTime + 1_000L;
            }
        }

        ControllablePolicy policy = new ControllablePolicy();

        // --------------------------------------------------------------------
        // 2. Prepare the TimeBasedRollingPolicy with a stubbed FileNamePattern
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern stubPattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(stubPattern.convert(Mockito.any())).thenReturn("rolled.log");

        // inject the stub pattern into the rolling policy (field is protected)
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(tbrp, stubPattern);

        // inject the rolling policy into the naming/triggering policy (field is protected)
        Field tbrpField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, tbrp);

        // --------------------------------------------------------------------
        // 3. Initialise internal state (atomicNextCheck, dateInCurrentPeriod)
        // --------------------------------------------------------------------
        // atomicNextCheck must be <= current time to trigger
        Field atomicNextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);
        AtomicLong atomicNextCheck = new AtomicLong(0L);
        atomicNextCheckField.set(policy, atomicNextCheck);

        // dateInCurrentPeriod is used only for logging; initialise to 0
        Field dateInCurrentPeriodField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("dateInCurrentPeriod");
        dateInCurrentPeriodField.setAccessible(true);
        dateInCurrentPeriodField.setLong(policy, 0L);

        // --------------------------------------------------------------------
        // 4. First call – should trigger (currentTime >= atomicNextCheck)
        // --------------------------------------------------------------------
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);               // forces getCurrentTime()
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Policy should have triggered", triggered);

        // atomicNextCheck must have been updated to now + 1_000
        long expectedNext = now + 1_000L;
        assertEquals("atomicNextCheck should be updated", expectedNext, atomicNextCheck.get());

        // elapsedPeriodsFileName must have been set by the stub pattern
        Field elapsedFileNameField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedFileNameField.setAccessible(true);
        String elapsedFileName = (String) elapsedFileNameField.get(policy);
        assertEquals("elapsedPeriodsFileName should be the stubbed value", "rolled.log", elapsedFileName);

        // --------------------------------------------------------------------
        // 5. Second call – should NOT trigger (currentTime < atomicNextCheck)
        // --------------------------------------------------------------------
        // set current time to a value *before* the next scheduled check
        policy.setCurrentTime(now + 500L); // 500 ms after now, still < now+1000
        boolean notTriggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Policy should NOT have triggered", notTriggered);

        // atomicNextCheck must remain unchanged
        assertEquals("atomicNextCheck must stay the same after a non‑triggering call",
                expectedNext, atomicNextCheck.get());
    }
}
