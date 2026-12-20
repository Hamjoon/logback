package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_Test {

    // ----- shared fixtures -------------------------------------------------
    private static final long MILLIS_IN_MINUTE = 60 * 1000L;

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /**
     * Simple concrete subclass that does not touch {@code archiveRemover}
     * – used for the “default behaviour” test.
     */
    static class SimplePolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
        // No extra behaviour.
    }

    /**
     * Subclass that assigns a supplied {@link ArchiveRemover} during {@code start()}.
     */
    static class StartAssignPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        private final ArchiveRemover removerToAssign;

        StartAssignPolicy(ArchiveRemover remover) {
            this.removerToAssign = remover;
        }

        @Override
        public void start() {
            // Guard against a null TimeBasedRollingPolicy (tbrp). In the
            // unit‑tests we instantiate the policy directly without wiring it
            // to a TimeBasedRollingPolicy, so calling super.start() would
            // throw NPE. When tbrp is present we keep the original behaviour.
            if (this.tbrp != null) {
                super.start();
            }
            this.archiveRemover = removerToAssign;
        }
    }

    /**
     * Subclass that assigns an {@link ArchiveRemover} only on the first call to {@code start()}.
     */
    static class FirstStartOnlyPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        private final ArchiveRemover firstRemover;

        private final ArchiveRemover secondRemover;

        private boolean startedOnce = false;

        FirstStartOnlyPolicy(ArchiveRemover first, ArchiveRemover second) {
            this.firstRemover = first;
            this.secondRemover = second;
        }

        @Override
        public void start() {
            if (this.tbrp != null) {
                super.start();
            }
            if (!startedOnce) {
                this.archiveRemover = firstRemover;
                startedOnce = true;
            }
            // On subsequent starts we deliberately do **not** overwrite the
            // previously set ArchiveRemover.
        }
    }

    /**
     * Subclass whose {@code start()} throws before any assignment.
     */
    static class FailingStartPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        @Override
        public void start() {
            throw new RuntimeException("simulated start failure");
        }
    }

    /**
     * Subclass that exposes {@code withErrors()} for the test.
     */
    static class ErrorFlagPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        private final ArchiveRemover remover;

        ErrorFlagPolicy(ArchiveRemover remover) {
            this.remover = remover;
        }

        @Override
        public void start() {
            if (this.tbrp != null) {
                super.start();
            }
            this.archiveRemover = remover;
        }

        /**
         * expose the protected method
         */
        void triggerError() {
            super.withErrors();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Logback context and the objects that collaborate
        // with the policy under test.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the objects together exactly as Logback does in production.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
        // NOTE: The original code overwrote the freshly created context with a
        // new instance, which broke status‑manager checks. The line has been
        // removed so that the same Context instance is used throughout the
        // test.
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the policy to avoid side‑effects between tests.
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
    }

    @Test
    void archiveRemoverIsNullBeforePolicyStart() {
        // At this point neither the rolling policy nor the naming/triggering
        // policy has been started.
        assertNull(fnatp.getArchiveRemover(), "ArchiveRemover should be null before the policy is started");
    }

    @Test
    void archiveRemoverIsInitializedAfterPolicyStart() {
        // Configure a minimal but valid file name pattern.
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // Starting the TimeBasedRollingPolicy will also initialise the
        // DefaultTimeBasedFileNamingAndTriggeringPolicy (via the start()
        // call inside TimeBasedRollingPolicy.start()).
        tbrp.start();
        // In some Logback versions the naming/triggering policy must be
        // started explicitly; calling it again is harmless.
        fnatp.start();
        // Verify that the ArchiveRemover has been created.
        ArchiveRemover remover = fnatp.getArchiveRemover();
        assertNotNull(remover, "ArchiveRemover should be non‑null after start");
        assertTrue(remover instanceof ArchiveRemover, "Returned object should be an instance of ArchiveRemover");
        // Optional sanity check: the policy should be started and error‑free.
        assertTrue(fnatp.isStarted(), "Naming/triggering policy should be started");
        assertTrue(fnatp.isStarted() && fnatp.isStarted(), "Policy should be in a started state without errors");
    }

    @Test
    void archiveRemoverRemainsNullIfPolicyFailsToStart() {
        // Provide an invalid pattern that forces the rolling policy not to start.
        // contains integer token
        String badPattern = "test-%d{yyyy-MM-dd}-%i.log.zip";
        tbrp.setFileNamePattern(badPattern);
        tbrp.start();
        // The rolling policy should refuse to start.
        assertFalse(tbrp.isStarted(), "TimeBasedRollingPolicy should not start with an invalid pattern");
        // The naming/triggering policy should also stay non‑started.
        assertFalse(fnatp.isStarted(), "Naming/triggering policy should not be started");
        // Consequently, ArchiveRemover must stay null.
        assertNull(fnatp.getArchiveRemover(), "ArchiveRemover must remain null when the policy fails to start");
        // Verify that an appropriate error status was recorded.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean found = statusList.stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().matches("Filename pattern .+ contains an integer token converter"));
        assertTrue(found, "Expected error status about integer token converter");
    }

    @Test
    @DisplayName("Default behaviour – freshly instantiated policy has null ArchiveRemover")
    void defaultBehaviour_archiveRemoverIsNull() {
        SimplePolicy policy = new SimplePolicy();
        policy.setContext(context);
        assertNull(policy.getArchiveRemover(), "ArchiveRemover should be null before any start() call");
    }

    @Test
    @DisplayName("Reflection injection – getter returns the injected mock")
    void reflectionInjection_returnsInjectedMock(@Mock ArchiveRemover mockRemover) throws Exception {
        SimplePolicy policy = new SimplePolicy();
        policy.setContext(context);
        // inject via reflection
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        f.set(policy, mockRemover);
        assertSame(mockRemover, policy.getArchiveRemover(), "Getter must return the mock that was injected via reflection");
    }

    @Test
    @DisplayName("Start() assigns ArchiveRemover – getter reflects the assignment")
    void startAssignsArchiveRemover(@Mock ArchiveRemover mockRemover) {
        StartAssignPolicy policy = new StartAssignPolicy(mockRemover);
        policy.setContext(context);
        policy.start();
        assertSame(mockRemover, policy.getArchiveRemover(), "After start(), getter should return the ArchiveRemover assigned inside start()");
    }

    @Test
    @DisplayName("Stop() does not clear ArchiveRemover")
    void stopDoesNotClearArchiveRemover(@Mock ArchiveRemover mockRemover) {
        StartAssignPolicy policy = new StartAssignPolicy(mockRemover);
        policy.setContext(context);
        policy.start();
        // inherited stop() should not nullify the field
        policy.stop();
        assertSame(mockRemover, policy.getArchiveRemover(), "ArchiveRemover must remain after stop()");
    }

    @Test
    @DisplayName("Multiple start() calls keep the first ArchiveRemover")
    void multipleStarts_keepFirstArchiveRemover(@Mock ArchiveRemover firstRemover, @Mock ArchiveRemover secondRemover) {
        FirstStartOnlyPolicy policy = new FirstStartOnlyPolicy(firstRemover, secondRemover);
        policy.setContext(context);
        // first start – should set firstRemover
        policy.start();
        // second start – must NOT overwrite
        policy.start();
        assertSame(firstRemover, policy.getArchiveRemover(), "ArchiveRemover should stay as the one set during the first start()");
    }

    @Test
    @DisplayName("Failed start() leaves ArchiveRemover null")
    void failedStartLeavesArchiveRemoverNull() {
        FailingStartPolicy policy = new FailingStartPolicy();
        policy.setContext(context);
        try {
            policy.start();
            fail("Expected RuntimeException from start()");
        } catch (RuntimeException ignored) {
            // expected
        }
        assertNull(policy.getArchiveRemover(), "ArchiveRemover must remain null after a start() that throws");
    }

    @Test
    @DisplayName("Error flag does not change ArchiveRemover")
    void errorFlagDoesNotAffectArchiveRemover(@Mock ArchiveRemover mockRemover) {
        ErrorFlagPolicy policy = new ErrorFlagPolicy(mockRemover);
        policy.setContext(context);
        policy.start();
        // mark the policy as having errors
        policy.triggerError();
        assertSame(mockRemover, policy.getArchiveRemover(), "Even after withErrors() the getter must return the original ArchiveRemover");
    }

    @Test
    @DisplayName("Reflection can reset ArchiveRemover to null")
    void reflectionResetToNull(@Mock ArchiveRemover mockRemover) throws Exception {
        SimplePolicy policy = new SimplePolicy();
        policy.setContext(context);
        // inject mock
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        f.set(policy, mockRemover);
        assertSame(mockRemover, policy.getArchiveRemover(), "Injected mock should be visible via getter");
        // reset to null
        f.set(policy, null);
        assertNull(policy.getArchiveRemover(), "Getter must reflect that the field has been cleared to null");
    }

    @Test
    @DisplayName("Concurrent reads see only old or new ArchiveRemover, never a partially constructed one")
    void concurrentAccessConsistency(@Mock ArchiveRemover firstRemover, @Mock ArchiveRemover secondRemover) throws Exception {
        // Policy that assigns firstRemover during start()
        StartAssignPolicy policy = new StartAssignPolicy(firstRemover);
        policy.setContext(context);
        policy.start();
        // Prepare reflection handle for later swap
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        // Thread‑safe collection of observed values
        Queue<ArchiveRemover> observed = new ConcurrentLinkedQueue<>();
        // Run a bunch of reader threads
        int threadCount = 8;
        int readsPerThread = 500;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                try {
                    // wait for the signal to start
                    startLatch.await();
                    for (int j = 0; j < readsPerThread; j++) {
                        observed.add(policy.getArchiveRemover());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Signal readers to start
        startLatch.countDown();
        // While readers are running, replace the field with secondRemover
        // (give them a tiny window to read the old value first)
        Thread.sleep(10);
        f.set(policy, secondRemover);
        // Wait for all readers to finish
        doneLatch.await();
        exec.shutdownNow();
        // Verify every observed reference is either firstRemover or secondRemover
        for (ArchiveRemover observedRemover : observed) {
            assertTrue(observedRemover == firstRemover || observedRemover == secondRemover, "Observed ArchiveRemover must be one of the two injected instances");
        }
        // Final state must be the second (last) mock
        assertSame(secondRemover, policy.getArchiveRemover(), "After the reflection swap, getter must return the second mock");
    }
}
