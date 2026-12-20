package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

class AbstractDiscriminator_start_Test {

    private TestDiscriminator discriminator;

    /**
     * Concrete test implementation of {@link AbstractDiscriminator}.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            // Not needed for the start() test
            return null;
        }

        @Override
        public String getKey() {
            // Simple key implementation for the test
            return "test";
        }

        @Override
        public boolean isStarted() {
            // Expose the protected flag for verification
            return started;
        }

        @Override
        public void stop() {
            // No lifecycle resources to clean up in this minimal stub
            started = false;
        }
    }

    /**
     * Subclass that overrides {@code start()} and delegates to {@code super.start()}.
     */
    private static class OverriddenStartDiscriminator extends AbstractDiscriminator<String> {

        boolean extraWorkDone = false;

        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        @Override
        public String getKey() {
            return "test";
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            // perform some extra work before delegating
            extraWorkDone = true;
            super.start();
        }

        @Override
        public void stop() {
            started = false;
        }
    }

    /**
     * Subclass whose constructor pre‑sets the {@code started} flag to {@code true}.
     */
    private static class PreStartedDiscriminator extends AbstractDiscriminator<String> {

        PreStartedDiscriminator() {
            // Simulate a component that is already started before start() is called
            this.started = true;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        @Override
        public String getKey() {
            return "test";
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void stop() {
            started = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation
        discriminator = new TestDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the discriminator in case future tests add behaviour
        if (discriminator != null && discriminator.isStarted()) {
            discriminator.stop();
        }
        discriminator = null;
    }

    @Test
    void startShouldSetStartedFlag() {
        // given: a freshly created discriminator that has not been started
        assertFalse(discriminator.isStarted(), "Pre‑condition: discriminator must be not started");
        // when: start() is invoked
        discriminator.start();
        // then: the internal started flag must be true
        assertTrue(discriminator.isStarted(), "start() should set the started flag to true");
    }

    @Test
    @DisplayName("Calling start() twice leaves started flag true and throws no exception")
    void startCalledTwiceIsIdempotent() {
        // first call
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After first start() the flag must be true");
        // second call – should be harmless
        assertDoesNotThrow((Executable) discriminator::start, "Calling start() a second time must not throw");
        assertTrue(discriminator.isStarted(), "After second start() the flag must still be true");
    }

    @Test
    @DisplayName("start() after stop() resets the started flag to true")
    void startAfterStopResetsFlag() {
        // start and then stop
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Started flag should be true after start()");
        discriminator.stop();
        assertFalse(discriminator.isStarted(), "Started flag should be false after stop()");
        // start again
        discriminator.start();
        assertTrue(discriminator.isStarted(), "After start() following stop(), the flag must be true again");
    }

    @Test
    @DisplayName("Overridden start() that delegates to super.start() results in started == true")
    void overriddenStartDelegatesToSuper() {
        OverriddenStartDiscriminator sub = new OverriddenStartDiscriminator();
        assertFalse(sub.isStarted(), "Pre‑condition: not started");
        assertFalse(sub.extraWorkDone, "Extra work should not have run yet");
        sub.start();
        assertTrue(sub.extraWorkDone, "The overridden start() must have performed its extra work");
        assertTrue(sub.isStarted(), "After delegating to super.start(), the discriminator must be started");
    }

    @Test
    @DisplayName("Concurrent start() invocations are safe and result in started == true")
    void concurrentStartInvocations() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // signal that this thread is ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // invoke the method under test
                discriminator.start();
                return null;
            }));
        }
        // Wait until all threads are ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        // Ensure all tasks complete without throwing
        for (Future<?> f : futures) {
            // will re‑throw any exception from the task
            f.get();
        }
        executor.shutdownNow();
        assertTrue(discriminator.isStarted(), "After concurrent start() calls the discriminator must be started");
    }

    @Test
    @DisplayName("Instance pre‑started via constructor remains started after calling start()")
    void preStartedInstanceRemainsStarted() {
        PreStartedDiscriminator preStarted = new PreStartedDiscriminator();
        assertTrue(preStarted.isStarted(), "Constructor should have set started flag to true");
        // calling start() again should leave the flag true and not cause side effects
        assertDoesNotThrow(preStarted::start, "Calling start() on an already started instance must not throw");
        assertTrue(preStarted.isStarted(), "Started flag must remain true after redundant start()");
    }
}
