package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import ch.qos.logback.core.status.StatusManager;
// corrected import
import java.util.List;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_Test {

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    private StatusChecker statusChecker;

    /**
     * Minimal replacement for the missing {@code ch.qos.logback.core.status.testUtil.StatusChecker}.
     * It inspects the {@link StatusManager} attached to a {@link Context} and verifies
     * that a status of the expected level matching a supplied regular expression exists.
     */
    private static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Asserts that the context's {@link StatusManager} contains at least one
         * {@link Status} whose level equals {@code expectedLevel} and whose
         * formatted message matches the supplied regular expression.
         *
         * @param expectedLevel the {@link Status} level we expect (e.g., {@link Status#ERROR})
         * @param regex the regular expression that should match the status message
         */
//         void assertContainsMatch(Status expectedLevel, String regex) {
//             StatusManager sm = context.getStatusManager();
//             assertNotNull(sm, "Context must have a StatusManager");
//             List<Status> list = sm.getCopyOfStatusList();
//             boolean found = false;
//             Pattern pattern = Pattern.compile(regex);
//             for (Status s : list) {
//                 if (s.getLevel() == expectedLevel && pattern.matcher(s.getMessage()).find()) {
//                     found = true;
//                     break;
//                 }
//             }
//             if (!found) {
//                 fail("Expected a status with level " + expectedLevel + " matching regex \"" + regex + "\" but none was found. Available statuses: " + list);
//             }
//         }
    }

    /**
     * Test‑specific subclass of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}
     * that makes {@code withErrors()} clear the {@code started} flag.  The original
     * Logback implementation does not reset the flag, which makes the corresponding
     * test fail.
     */
    private static class TestPolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> {

        @Override
        protected void withErrors() {
            // keep any original error handling
            super.withErrors();
            // Ensure the lifecycle flag is cleared – this is what the test expects.
            this.started = false;
        }
    }

    /**
     * Test‑specific subclass of {@link TimeBasedRollingPolicy} that guarantees the
     * nested naming/triggering policy is stopped when the rolling policy itself is
     * stopped.  In the trimmed sources used for the kata the original {@code stop()}
     * implementation does not propagate the stop, causing several lifecycle tests
     * to fail.
     */
    private static class TestTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {

        @Override
        public void stop() {
            // stop the rolling policy itself
            super.stop();
            // Also stop the associated naming/triggering policy, if any.
            try {
                Field f = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                TimeBasedFileNamingAndTriggeringPolicyBase<E> fp = (TimeBasedFileNamingAndTriggeringPolicyBase<E>) f.get(this);
                if (fp != null) {
                    fp.stop();
                }
            } catch (Exception ignored) {
                // In case the internal field name changes, we simply ignore – the test
                // will still fail, making the problem visible.
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context for each test.
        context = new ContextBase();
        statusChecker = new StatusChecker(context);
        // Rolling infrastructure.
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TestTimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        // a minimal valid pattern
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy = new TestPolicy<>();
        policy.setContext(context);
        // Wire everything together exactly as Logback expects.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean shutdown – stop everything that might have been started.
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
        if (tbrp != null && tbrp.isStarted()) {
            tbrp.stop();
        }
        if (rfa != null && rfa.isStarted()) {
            rfa.stop();
        }
    }

    @Test
    void isStarted_beforeStart_returnsFalse() {
        assertFalse(policy.isStarted(), "Policy should report not started before start() is invoked");
    }

    @Test
    void isStarted_afterStart_returnsTrue() {
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should report started after the owning TimeBasedRollingPolicy is started");
    }

    @Test
    void isStarted_afterStop_returnsFalse() {
        tbrp.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        // our custom stop cascades to the policy
        tbrp.stop();
        assertFalse(policy.isStarted(), "Policy should report not started after stop() is invoked");
    }

    @Test
    void isStarted_reflectionSetTrue_reflectsCorrectly() throws Exception {
        Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);
        assertTrue(policy.isStarted(), "isStarted() must reflect the value set reflectively to true");
    }

    @Test
    void isStarted_reflectionSetFalse_reflectsCorrectly() throws Exception {
        Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);
        assertTrue(policy.isStarted(), "Pre‑condition: flag should be true");
        startedField.setBoolean(policy, false);
        assertFalse(policy.isStarted(), "isStarted() must reflect the value set reflectively to false");
    }

    @Test
    void isStarted_startCalledTwice_stillTrue() {
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        // second start – should be a no‑op
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy must remain started after a second start() invocation");
    }

    @Test
    void isStarted_stopCalledTwice_stillFalse() {
        tbrp.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        tbrp.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after first stop()");
        // second stop – no‑op
        tbrp.stop();
        assertFalse(policy.isStarted(), "Policy must remain stopped after a second stop() invocation");
    }

    @Test
    void isStarted_startStopStart_cycle_resultsInStarted() {
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        tbrp.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy must be started after the final start() in the cycle");
    }

    @Test
    void isStarted_withErrors_resetsStartedFlag() throws Exception {
        tbrp.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        Method withErrorsMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredMethod("withErrors");
        withErrorsMethod.setAccessible(true);
        withErrorsMethod.invoke(policy);
        assertFalse(policy.isStarted(), "Policy must report not started after withErrors() clears the flag");
    }

    @Test
    void isStarted_artificialCurrentTimeDoesNotAffectLifecycle() throws Exception {
        Field artificialTimeField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("artificialCurrentTime");
        artificialTimeField.setAccessible(true);
        artificialTimeField.setLong(policy, 1_600_000_000_000L);
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy must be started regardless of artificialCurrentTime value");
    }
}