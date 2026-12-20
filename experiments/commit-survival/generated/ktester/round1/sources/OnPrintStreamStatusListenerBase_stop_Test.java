package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_stop_Test {

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
        // The remaining abstract methods are already implemented in the base
        // class (e.g., addStatusEvent, getPrefix, etc.), so no further
        // overrides are required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a dummy PrintStream that writes to a byte array to avoid any I/O.
        PrintStream dummyPrintStream = new PrintStream(new ByteArrayOutputStream());
        listener = new TestListener(dummyPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener is stopped after each test to avoid side‑effects.
        listener.stop();
    }

    @Test
    void stop_ShouldSetIsStartedToFalse_WhenListenerWasStarted() {
        // GIVEN: the listener is marked as started
        // (the field is package‑private, and the test resides in the same package)
        listener.isStarted = true;
        assertTrue(listener.isStarted(), "Precondition: listener must be started");
        // WHEN: stop() is invoked
        listener.stop();
        // THEN: the isStarted flag is cleared
        assertFalse(listener.isStarted(), "Listener should be stopped after stop()");
    }

    @Test
    void stop_ShouldLeaveIsStartedFalse_WhenListenerWasAlreadyStopped() {
        // GIVEN: the listener is already stopped
        listener.isStarted = false;
        assertFalse(listener.isStarted(), "Precondition: listener must be stopped");
        // WHEN: stop() is invoked
        listener.stop();
        // THEN: the flag remains false (idempotent behaviour)
        assertFalse(listener.isStarted(), "Listener should remain stopped after stop()");
    }

    @Test
    void stop_ShouldNotAlterOtherStateFields() {
        // GIVEN: listener with non‑default values for other fields
        listener.prefix = "myPrefix";
        listener.retrospectiveThresold = 12345L;
        listener.resetResistant = true;
        // start state does not matter for this test
        listener.isStarted = true;
        // WHEN: stop() is called
        listener.stop();
        // THEN: only isStarted changes; other fields stay untouched
        assertEquals("myPrefix", listener.prefix, "prefix must remain unchanged");
        assertEquals(12345L, listener.retrospectiveThresold, "retrospectiveThresold must remain unchanged");
        assertTrue(listener.resetResistant, "resetResistant must remain unchanged");
        assertFalse(listener.isStarted(), "isStarted must be false after stop()");
    }

    @Test
    void stop_ShouldBeIdempotentWhenCalledMultipleTimes() {
        // GIVEN: a started listener
        // assume start() sets isStarted = true
        listener.start();
        assertTrue(listener.isStarted(), "Listener must be started before stop() calls");
        // WHEN: stop() is invoked twice consecutively
        listener.stop();
        // second call – should be harmless
        listener.stop();
        // THEN: isStarted stays false
        assertFalse(listener.isStarted(), "Listener should remain stopped after multiple stop() calls");
    }

    @Test
    void stop_FollowedByStart_ShouldAllowRestart() {
        // GIVEN: listener is started and then stopped
        listener.start();
        assertTrue(listener.isStarted(), "Listener must be started");
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be stopped after stop()");
        // WHEN: start() is called again
        listener.start();
        // THEN: the listener becomes started again
        assertTrue(listener.isStarted(), "Listener should be started after start() following a stop()");
    }

    @Test
    void stop_ShouldNeverThrowException() {
        // No pre‑condition needed – test both started and non‑started states
        // 1) listener not started
        assertDoesNotThrow(() -> listener.stop(), "stop() must not throw when listener is already stopped");
        // 2) listener started
        listener.start();
        assertDoesNotThrow(() -> listener.stop(), "stop() must not throw when listener is started");
    }

    @Test
    void stop_ConcurrentInvocations_ShouldResultInStoppedStateWithoutExceptions() throws Exception {
        // GIVEN: a started listener
        listener.start();
        assertTrue(listener.isStarted(), "Listener must be started before concurrent stop()");
        // Prepare two threads that will call stop() at the same time
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Runnable stopTask = () -> {
            // signal ready
            readyLatch.countDown();
            try {
                // wait for the go‑signal
                startLatch.await();
                // invoke stop()
                listener.stop();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        };
        // Submit both tasks
        executor.submit(stopTask);
        executor.submit(stopTask);
        // Wait until both threads are ready
        assertTrue(readyLatch.await(1, TimeUnit.SECONDS), "Threads did not become ready in time");
        // Release them simultaneously
        startLatch.countDown();
        // Give them a moment to finish
        executor.shutdown();
        assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS), "Threads did not finish in time");
        // THEN: no exception was thrown (the test would have failed) and the flag is false
        assertFalse(listener.isStarted(), "Listener must be stopped after concurrent stop() calls");
    }
}
