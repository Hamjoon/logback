package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.FileAppender;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getTriggeringPolicy_Test {

    private RollingFileAppender<Object> appender;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private RollingPolicy mockRollingPolicy;

    /**
     * Minimal concrete TriggeringPolicy implementation – does nothing.
     */
    static class DummyTriggeringPolicy implements TriggeringPolicy<Object> {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    /**
     * Second dummy implementation used to verify replacement behaviour.
     */
    static class SecondDummyTriggeringPolicy implements TriggeringPolicy<Object> {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        appender = new RollingFileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any file handles
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void getTriggeringPolicy_returnsNullWhenNotSet() {
        // By default, no triggering policy has been assigned.
        assertNull(appender.getTriggeringPolicy(), "Expected getTriggeringPolicy() to return null when no policy has been set");
    }

    @Test
    void getTriggeringPolicy_returnsPolicyAfterSet() {
        // Assign a mocked TriggeringPolicy.
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // Verify that the getter returns exactly the same instance that was set.
        TriggeringPolicy<Object> returnedPolicy = appender.getTriggeringPolicy();
        assertNotNull(returnedPolicy, "Expected getTriggeringPolicy() to return a non‑null value after setting a policy");
        assertSame(mockTriggeringPolicy, returnedPolicy, "Expected getTriggeringPolicy() to return the same instance that was set via setTriggeringPolicy");
    }

    @Test
    void getTriggeringPolicy_returnsPolicyAfterStart() {
        // Set a concrete policy.
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(policy);
        // Minimal required configuration for start().
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setFile("dummy.log");
        appender.start();
        // The getter must still return the same instance.
        assertSame(policy, appender.getTriggeringPolicy(), "Policy should remain unchanged after appender.start()");
    }

    @Test
    void getTriggeringPolicy_returnsNullAfterExplicitReset() {
        // Set then clear the policy.
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setTriggeringPolicy(null);
        assertNull(appender.getTriggeringPolicy(), "Expected getTriggeringPolicy() to return null after explicit reset");
    }

    @Test
    void getTriggeringPolicy_returnsSecondPolicyAfterReplacement() {
        DummyTriggeringPolicy first = new DummyTriggeringPolicy();
        SecondDummyTriggeringPolicy second = new SecondDummyTriggeringPolicy();
        appender.setTriggeringPolicy(first);
        // Replace with a different implementation.
        appender.setTriggeringPolicy(second);
        assertSame(second, appender.getTriggeringPolicy(), "The second setTriggeringPolicy call should replace the first one");
    }

    @Test
    void getTriggeringPolicy_retainsPolicyAfterStartAndStopLifecycle() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(policy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setFile("dummy.log");
        appender.start();
        appender.stop();
        // The policy reference must survive the stop() call.
        assertSame(policy, appender.getTriggeringPolicy(), "Policy should still be present after start() and stop()");
    }

    @Test
    void getTriggeringPolicy_unchangedAfterRolloverInvocation() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(policy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setFile("dummy.log");
        appender.start();
        // rollover() may delegate to the rollingPolicy; the mock does nothing.
        appender.rollover();
        assertSame(policy, appender.getTriggeringPolicy(), "Policy reference must remain unchanged after rollover()");
    }

    @Test
    void getTriggeringPolicy_threadSafetyDuringConcurrentUpdates() throws Exception {
        // Initial policy.
        DummyTriggeringPolicy initial = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(initial);
        // Prepare a new policy that will replace the initial one.
        DummyTriggeringPolicy replacement = new DummyTriggeringPolicy();
        // Thread pool for readers.
        ExecutorService readerPool = Executors.newFixedThreadPool(5);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<TriggeringPolicy<Object>>> futures = new ArrayList<>();
        // Submit reader tasks that repeatedly call getTriggeringPolicy().
        for (int i = 0; i < 5; i++) {
            futures.add(readerPool.submit(() -> {
                // wait for the writer to start
                startLatch.await();
                TriggeringPolicy<Object> lastSeen = null;
                for (int j = 0; j < 1000; j++) {
                    lastSeen = appender.getTriggeringPolicy();
                }
                return lastSeen;
            }));
        }
        // Writer thread that swaps the policy after a short pause.
        Thread writer = new Thread(() -> {
            try {
                // release readers
                startLatch.countDown();
                // Small pause to increase interleaving.
                Thread.sleep(10);
                appender.setTriggeringPolicy(replacement);
            } catch (InterruptedException ignored) {
            }
        });
        writer.start();
        // Wait for all tasks.
        writer.join();
        readerPool.shutdown();
        assertTrue(readerPool.awaitTermination(5, TimeUnit.SECONDS), "Reader threads did not finish in time");
        // Verify that the final policy is the replacement instance.
        assertSame(replacement, appender.getTriggeringPolicy(), "After concurrent updates, getTriggeringPolicy() must return the most recent policy");
        // Additionally, ensure that none of the reader threads observed a null or partially constructed object.
        for (Future<TriggeringPolicy<Object>> f : futures) {
            TriggeringPolicy<Object> observed = f.get();
            assertNotNull(observed, "Reader thread observed a null policy");
            // The observed instance should be either the initial or the replacement one.
            assertTrue(observed == initial || observed == replacement, "Reader thread observed an unexpected policy instance");
        }
    }

    @Test
    void getTriggeringPolicy_idempotentGetter() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(policy);
        // Call the getter multiple times without any intervening state changes.
        TriggeringPolicy<Object> firstCall = appender.getTriggeringPolicy();
        TriggeringPolicy<Object> secondCall = appender.getTriggeringPolicy();
        TriggeringPolicy<Object> thirdCall = appender.getTriggeringPolicy();
        assertSame(firstCall, secondCall, "Repeated calls must return the identical instance");
        assertSame(secondCall, thirdCall, "Repeated calls must return the identical instance");
    }
}
