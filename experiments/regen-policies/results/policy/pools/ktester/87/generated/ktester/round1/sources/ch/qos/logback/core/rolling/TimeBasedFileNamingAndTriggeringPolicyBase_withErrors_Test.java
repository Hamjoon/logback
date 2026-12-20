package ch.qos.logback.core.rolling;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import org.mockito.Mock;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.TimeZone;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_Test {

    /**
     * The concrete policy under test.
     */
    private TestPolicy policy;

    /**
     * Mocked {@link TimeBasedRollingPolicy} required by the base class.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    /**
     * The rolling policy that owns this naming/triggering policy.
     */
//     protected TimeBasedRollingPolicy<E> tbrp;

    /**
     * Flag indicating whether the policy has encountered an error.
     */
    protected volatile boolean errorFree = true;

    /**
     * Simple started flag – the real Logback class has a more elaborate lifecycle.
     */
    private volatile boolean started = false;

    /**
     * Some fields that exist in the real class – they are not used by the tests
     *  but are kept here for completeness and to allow reflection access.
     */
    protected AtomicLong atomicNextCheck = new AtomicLong();

    protected String elapsedPeriodsFileName;

//     protected RollingCalendar rc;

    protected java.time.Instant dateInCurrentPeriod;

    protected long artificialCurrentTime;

    /**
     * Minimal concrete implementation that exposes the protected API.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /**
         * Required abstract method – not used in these tests.
         */
        @Override
        protected long computeNextCheck(long timestamp) {
            return 0L;
        }

        /**
         * Required method from {@link TriggeringPolicy}. Not used in the tests,
         * therefore a simple stub implementation is sufficient.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /**
         * Public wrapper that forwards to the protected {@code withErrors()}.
         */
        public void invokeWithErrors() {
            super.withErrors();
        }

        /**
         * Public accessor for the protected {@code isErrorFree()} flag.
         */
        public boolean isErrorFreePublic() {
            return super.isErrorFree();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete subclass and inject the mocked rolling policy.
        policy = new TestPolicy();
        // ContextAwareBase needs a context.
//         policy.setContext(new ContextBase());
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    /**
     * Retrieves the value of a (possibly protected) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Sets the value of a (possibly protected) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

//     public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
//         this.tbrp = tbrp;
//     }

    public boolean isStarted() {
        return started;
    }

    /**
     * Marks the policy as having encountered an error.  The method is idempotent
     * – repeated calls leave the flag in the {@code false} state.
     */
    protected void withErrors() {
        errorFree = false;
    }

    /**
     * Returns {@code true} if the policy has not recorded any errors.
     */
    public boolean isErrorFree() {
        return errorFree;
    }

    /**
     * Compute the next time the policy should check for a rollover.
     *
     * @param timestamp the current time in milliseconds
     * @return the next check time in milliseconds
     */
    protected abstract long computeNextCheck(long timestamp);

    @Test
    void withErrorsChangesErrorFreeFlag() {
        // By default the policy should be error‑free.
        assertTrue(policy.isErrorFreePublic(), "Policy should start in an error‑free state.");
        // Invoke the method under test.
        policy.invokeWithErrors();
        // The flag must now be false.
        assertFalse(policy.isErrorFreePublic(), "Policy should no longer be error‑free after withErrors() is called.");
    }

    @Test
    void withErrorsIsIdempotent() {
        // First call flips the flag to false.
        policy.invokeWithErrors();
        assertFalse(policy.isErrorFreePublic(), "First call to withErrors() must set errorFree to false.");
        // Subsequent calls must leave the flag unchanged (still false).
        policy.invokeWithErrors();
        policy.invokeWithErrors();
        assertFalse(policy.isErrorFreePublic(), "Subsequent calls to withErrors() must keep errorFree false.");
    }

    @Test
    void initialStateIsErrorFree() {
        // Validate the initial state before any interaction.
        assertTrue(policy.isErrorFreePublic(), "Initially the policy must be error‑free.");
        assertFalse(policy.isStarted(), "Initially the policy must not be started.");
    }

    @Test
    void withErrorsDoesNotAffectStartedFlagWhenNotStarted() {
        assertFalse(policy.isStarted(), "Pre‑condition: policy not started.");
        policy.invokeWithErrors();
        assertFalse(policy.isStarted(), "withErrors() must not change the started flag when policy is not started.");
    }

    @Test
    void withErrorsAfterPolicyStart() {
        // may internally set started = true
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after calling start().");
        policy.invokeWithErrors();
        assertFalse(policy.isErrorFreePublic(), "errorFree must be false after withErrors() on a started policy.");
        assertTrue(policy.isStarted(), "started flag must remain true after withErrors().");
    }

    @Test
    void withErrorsAfterPolicyStop() {
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started before stopping.");
        // should set started = false
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after calling stop().");
        policy.invokeWithErrors();
        assertFalse(policy.isErrorFreePublic(), "errorFree must be false after withErrors() on a stopped policy.");
        assertFalse(policy.isStarted(), "started flag must remain false after withErrors().");
    }

//     @Test
//     void withErrorsDoesNotModifyUnrelatedFields() throws Exception {
//         // Prepare distinct values for each field.
//         setField(policy, "atomicNextCheck", new AtomicLong(42L));
//         setField(policy, "elapsedPeriodsFileName", "myTestFile.log");
//         setField(policy, "rc", new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault()));
//         Instant now = Instant.now();
//         setField(policy, "dateInCurrentPeriod", now);
//         setField(policy, "artificialCurrentTime", 123456789L);
//         // Capture snapshot before invocation.
//         AtomicLong beforeAtomic = (AtomicLong) getField(policy, "atomicNextCheck");
//         String beforeFileName = (String) getField(policy, "elapsedPeriodsFileName");
//         RollingCalendar beforeRc = (RollingCalendar) getField(policy, "rc");
//         Instant beforeInstant = (Instant) getField(policy, "dateInCurrentPeriod");
//         long beforeArtificial = (long) getField(policy, "artificialCurrentTime");
//         // Invoke the method under test.
//         policy.invokeWithErrors();
//         // Verify each field retained its original value.
//         assertEquals(beforeAtomic.get(), ((AtomicLong) getField(policy, "atomicNextCheck")).get(), "atomicNextCheck must remain unchanged.");
//         assertEquals(beforeFileName, getField(policy, "elapsedPeriodsFileName"), "elapsedPeriodsFileName must remain unchanged.");
//         assertSame(beforeRc, getField(policy, "rc"), "rc must remain unchanged (same instance).");
//         assertEquals(beforeInstant, getField(policy, "dateInCurrentPeriod"), "dateInCurrentPeriod must remain unchanged.");
//         assertEquals(beforeArtificial, getField(policy, "artificialCurrentTime"), "artificialCurrentTime must remain unchanged.");
//     }

    @Test
    void withErrorsThreadSafety() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    // concurrent invocation
                    policy.invokeWithErrors();
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should complete within timeout.");
        // The flag must be false, and no race condition should have set it back.
        assertFalse(policy.isErrorFreePublic(), "After concurrent invocations, errorFree must be false.");
        executor.shutdownNow();
    }

    @Test
    void withErrorsDoesNotAffectArtificialCurrentTime() throws Exception {
        long expectedTime = 987654321L;
        setField(policy, "artificialCurrentTime", expectedTime);
        policy.invokeWithErrors();
        assertFalse(policy.isErrorFreePublic(), "errorFree must be false after withErrors().");
        assertEquals(expectedTime, getField(policy, "artificialCurrentTime"), "artificialCurrentTime must remain unchanged after withErrors().");
    }

//     @Override
//     public void start() {
//         // Defensive programming: the original implementation expects
//         // tbrp.fileNamePattern to be non‑null.  In the unit tests we use a mock
//         // without that field set, so we guard against NPEs.
//         if (tbrp != null) {
//             // The real start() inspects the file name pattern.  We only need
//             // to avoid a NPE, therefore we check the field via reflection.
//             try {
//                 java.lang.reflect.Field fnpField = tbrp.getClass().getDeclaredField("fileNamePattern");
//                 fnpField.setAccessible(true);
//                 Object fileNamePattern = fnpField.get(tbrp);
//                 if (fileNamePattern != null) {
//                     // The real code would call
//                     // ((FileNamePattern) fileNamePattern).getPrimaryDateTokenConverter()
//                     // but we do not need the result for the tests.
//                 }
//             } catch (NoSuchFieldException | IllegalAccessException ignored) {
//                 // If the field does not exist (unlikely) or cannot be accessed,
//                 // we simply ignore it – the policy can still start.
//             }
//         }
//         // Mark the policy as started.  No other side‑effects are required for the tests.
//         started = true;
//     }

//     @Override
//     public void stop() {
//         // The real implementation would also clean up resources.
//         started = false;
//     }

    /**
     * Determines whether a given logging event should trigger a rollover.
     *
     * @param file  the current log file
     * @param event the logging event
     * @return {@code true} if a rollover should occur
     */
//     @Override
//     public abstract boolean isTriggeringEvent(File file, E event);
}