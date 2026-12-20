package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.*;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getTriggeringPolicy_Test {

    private RollingFileAppender<Object> rfa;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Minimal dummy implementation of {@link TriggeringPolicy}.
     */
    private static class DummyTriggeringPolicy<E> implements TriggeringPolicy<E> {

        private final String name;

        DummyTriggeringPolicy() {
            this.name = "default";
        }

        DummyTriggeringPolicy(String name) {
            this.name = name;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            return false;
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String toString() {
            return "DummyTriggeringPolicy{" + name + '}';
        }
    }

    /**
     * Minimal dummy implementation of {@link RollingPolicy}.
     */
    private static class DummyRollingPolicy implements RollingPolicy {

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void rollover() {
            // No‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // No‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            // The dummy does not perform compression.
            return CompressionMode.NONE;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        rfa = new RollingFileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (rfa != null && rfa.isStarted()) {
            rfa.stop();
        }
    }

    @Test
    @DisplayName("getTriggeringPolicy() returns null when no policy has been set")
    void getTriggeringPolicyReturnsNullWhenNotSet() {
        // When a new RollingFileAppender is created and no policy is configured,
        // getTriggeringPolicy() should return null.
        assertNull(rfa.getTriggeringPolicy(), "Expected getTriggeringPolicy() to return null before any policy is set");
    }

    @Test
    @DisplayName("getTriggeringPolicy() returns the policy that was set")
    void getTriggeringPolicyReturnsSetPolicy() {
        // Arrange: set a mocked TriggeringPolicy on the appender.
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        // Act: retrieve the policy via the getter.
        TriggeringPolicy<Object> returnedPolicy = rfa.getTriggeringPolicy();
        // Assert: the returned instance should be the same as the one we set.
        assertSame(mockTriggeringPolicy, returnedPolicy, "getTriggeringPolicy() should return the exact instance that was set via setTriggeringPolicy()");
    }

    @Test
    @DisplayName("Multiple setTriggeringPolicy calls keep the most recent instance")
    void getTriggeringPolicyReflectsMostRecentAssignment() {
        TriggeringPolicy<Object> first = new DummyTriggeringPolicy<>();
        TriggeringPolicy<Object> second = new DummyTriggeringPolicy<>();
        rfa.setTriggeringPolicy(first);
        assertSame(first, rfa.getTriggeringPolicy(), "First assignment should be returned");
        rfa.setTriggeringPolicy(second);
        assertSame(second, rfa.getTriggeringPolicy(), "After second assignment, getter must return the new instance");
    }

    @Test
    @DisplayName("Explicit null assignment resets the policy to null")
    void getTriggeringPolicyReturnsNullAfterExplicitNull() {
        rfa.setTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rfa.getTriggeringPolicy(), "Pre‑condition: policy should be non‑null");
        rfa.setTriggeringPolicy(null);
        assertNull(rfa.getTriggeringPolicy(), "After setting null, getter must return null");
    }

    @Test
    @DisplayName("Policy set before start() remains unchanged after start")
    void policyRemainsAfterStart() throws IOException {
        TriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        rfa.setTriggeringPolicy(policy);
        // start() may require a file; provide a temporary one.
        File tmp = File.createTempFile("rfa", ".log");
        rfa.setFile(tmp.getAbsolutePath());
        rfa.start();
        assertTrue(rfa.isStarted(), "Appender should be started");
        assertSame(policy, rfa.getTriggeringPolicy(), "Policy must stay the same after start()");
    }

    @Test
    @DisplayName("When start() is called without a policy, getter still returns null")
    void startWithoutPolicyKeepsNull() throws IOException {
        File tmp = File.createTempFile("rfa", ".log");
        rfa.setFile(tmp.getAbsolutePath());
        rfa.start();
        assertTrue(rfa.isStarted(), "Appender should be started");
        assertNull(rfa.getTriggeringPolicy(), "Getter must return null when no policy was set before start()");
    }

    @Test
    @DisplayName("Policy set before start() is still accessible after stop()")
    void policyRemainsAfterStop() throws IOException {
        TriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        rfa.setTriggeringPolicy(policy);
        File tmp = File.createTempFile("rfa", ".log");
        rfa.setFile(tmp.getAbsolutePath());
        rfa.start();
        rfa.stop();
        assertFalse(rfa.isStarted(), "Appender should be stopped");
        assertSame(policy, rfa.getTriggeringPolicy(), "Policy must still be available after stop()");
    }

    @Test
    @DisplayName("Setting a RollingPolicy after a TriggeringPolicy does not affect the stored TriggeringPolicy")
    void rollingPolicyDoesNotOverwriteTriggeringPolicy() {
        TriggeringPolicy<Object> triggerPolicy = new DummyTriggeringPolicy<>();
        RollingPolicy rollingPolicy = new DummyRollingPolicy();
        rfa.setTriggeringPolicy(triggerPolicy);
        rfa.setRollingPolicy(rollingPolicy);
        assertSame(triggerPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should remain unchanged after setting RollingPolicy");
    }

    @Test
    @DisplayName("Concurrent set/get of TriggeringPolicy yields the most recent assignment")
    void concurrentSetAndGetPolicy() throws Exception {
        // Initial policy (A)
        TriggeringPolicy<Object> policyA = new DummyTriggeringPolicy<>("A");
        TriggeringPolicy<Object> policyB = new DummyTriggeringPolicy<>("B");
        rfa.setTriggeringPolicy(policyA);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        // Thread 1: repeatedly read the policy.
        executor.submit(() -> {
            try {
                startLatch.await();
                for (int i = 0; i < 10_000; i++) {
                    TriggeringPolicy<Object> p = rfa.getTriggeringPolicy();
                    // The getter must never return null during concurrent access.
                    assertNotNull(p, "Getter must never return null during concurrent access");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Thread 2: replace the policy with B.
        executor.submit(() -> {
            try {
                // signal both threads to start
                startLatch.countDown();
                // small pause to increase interleaving chance
                Thread.sleep(10);
                rfa.setTriggeringPolicy(policyB);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Wait for both threads to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // The final observed value must be the most recent assignment (policyB).
        assertSame(policyB, rfa.getTriggeringPolicy(), "After concurrent modification the getter must return the latest policy (B)");
    }
}
