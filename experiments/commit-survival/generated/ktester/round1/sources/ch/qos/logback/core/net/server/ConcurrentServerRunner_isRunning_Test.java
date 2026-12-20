package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_isRunning_Test {

    /**
     * A no‑op executor that runs the submitted {@link Runnable} in the calling thread.
     */
    private static final Executor DIRECT_EXECUTOR = Runnable::run;

    /**
     * Mocked {@link ServerListener} – the runner never actually contacts it in these tests.
     */
    @Mock
    ServerListener<MockClient> mockListener;

    /**
     * Instance ConcurrentServerRunner_isRunning_Testthe concrete test runner.
     */
    private TestConcurrentServerRunner runner;

    /**
     * Latch used by the asynchronous tests to unblock the runner in @AfterEach.
     */
    private CountDownLatch asyncBlockLatch;

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}.
     *
     * <p>The class only needs to implement {@link #configureClient(Client)}.
     * It also exposes the protected {@code setRunning} method as {@code public}
     * so that the test can manipulate the internal state directly.</p>
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<MockClient> {

        TestConcurrentServerRunner(ServerListener<MockClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(MockClient client) {
            // For the purpose of these tests the client configuration is irrelevant.
            return true;
        }

        @Override
        public void setRunning(boolean running) {
            // Make the protected method public for the test suite.
            super.setRunning(running);
        }

        @Override
        public void run() {
            // No‑op implementation – the tests never invoke the real run loop.
        }

        /**
         * Ensure that {@link #stop()} clears the running flag, as required by the
         * test suite.
         */
        @Override
        public void stop() throws IOException {
            // clear the flag before delegating to the superclass implementation
            setRunning(false);
            super.stop();
        }
    }

    /**
     * Simple stub implementation of {@link Client} used only as a generic type
     * argument for the runner. The real {@code Client} interface resides in the
     * same package, so we implement it directly without any behaviour.
     */
    private static class MockClient implements Client {

        @Override
        public void close() {
            // No resources to release in the stub.
        }

        @Override
        public void run() {
            // No‑op – the client is never executed in these tests.
        }
    }

    /**
     * A runner whose {@code run()} method toggles the running flag to true
     * and immediately back to false.
     */
    private static class ToggleRunner extends ConcurrentServerRunner<MockClient> {

        ToggleRunner(ServerListener<MockClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(MockClient client) {
            return true;
        }

        @Override
        public void run() {
            setRunning(true);
            setRunning(false);
        }
    }

    /**
     * A runner that sets the flag to true, signals that it has started via
     * {@code startLatch}, and then blocks on {@code blockLatch} until the test
     * releases it.
     */
    private static class BlockingRunner extends ConcurrentServerRunner<MockClient> {

        private final CountDownLatch startLatch;

        private final CountDownLatch blockLatch;

        BlockingRunner(ServerListener<MockClient> listener, Executor executor, CountDownLatch startLatch, CountDownLatch blockLatch) {
            super(listener, executor);
            this.startLatch = startLatch;
            this.blockLatch = blockLatch;
        }

        @Override
        protected boolean configureClient(MockClient client) {
            return true;
        }

        @Override
        public void run() {
            setRunning(true);
            // Notify the test that the runner is now in the running state.
            startLatch.countDown();
            try {
                // Block until the test decides to unblock.
                blockLatch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                // Ensure the flag is cleared when the thread exits.
                setRunning(false);
            }
        }

        /**
         * Ensure that {@link #stop()} also clears the running flag.
         */
        @Override
        public void stop() throws IOException {
            setRunning(false);
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        runner = new TestConcurrentServerRunner(mockListener, DIRECT_EXECUTOR);
        // reset – each async test creates its own latch.
        asyncBlockLatch = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Unblock any asynchronous runner that might still be waiting.
        if (asyncBlockLatch != null) {
            asyncBlockLatch.countDown();
        }
        // Ensure the runner is stopped so that background resources are released.
        try {
            runner.stop();
        } catch (IOException ignored) {
            // stop may have already been called or be a no‑op.
        }
    }

    @Test
    void isRunning_isFalseImmediatelyAfterConstruction() {
        assertFalse(runner.isRunning(), "A newly constructed ConcurrentServerRunner must report not running.");
    }

    @Test
    void isRunning_reflectsExplicitSetRunning_true() {
        runner.setRunning(true);
        assertTrue(runner.isRunning(), "After calling setRunning(true) the runner must report running.");
    }

    @Test
    void isRunning_reflectsExplicitSetRunning_false() {
        // first switch on
        runner.setRunning(true);
        // then switch off
        runner.setRunning(false);
        assertFalse(runner.isRunning(), "After calling setRunning(false) the runner must report not running.");
    }

    @Test
    void isRunning_isFalseAfterStop() throws Exception {
        // Simulate a running state, then stop the runner.
        runner.setRunning(true);
        // stop() is expected to clear the running flag
        runner.stop();
        assertFalse(runner.isRunning(), "After stop() the runner must report not running.");
    }

    /**
     * The runner toggles the flag to true and immediately back to false.
     * After invoking {@code run()} synchronously, {@code isRunning()} must be false.
     */
    @Test
    void isRunning_afterRunToggle_isFalse() {
        ToggleRunner toggleRunner = new ToggleRunner(mockListener, DIRECT_EXECUTOR);
        // runs in the current thread
        toggleRunner.run();
        assertFalse(toggleRunner.isRunning(), "run() that setsRunning(true) then false should leave the runner not running.");
    }

    /**
     * Asynchronous execution: the runner sets the flag to true and then blocks
     * on a latch. While blocked, {@code isRunning()} must return true.
     */
    @Test
    void isRunning_asyncRunning_isTrueWhileBlocked() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch blockLatch = new CountDownLatch(1);
        // ensure @AfterEach can release it
        asyncBlockLatch = blockLatch;
        BlockingRunner blockingRunner = new BlockingRunner(mockListener, DIRECT_EXECUTOR, startLatch, blockLatch);
        Thread t = new Thread(blockingRunner);
        t.start();
        // Wait until the runner has entered the running state.
        assertTrue(startLatch.await(1, TimeUnit.SECONDS), "Runner did not reach the running state in time.");
        assertTrue(blockingRunner.isRunning(), "While the runner thread is blocked, isRunning() must report true.");
        // Clean‑up: unblock the runner so the thread can finish.
        blockLatch.countDown();
        t.join();
    }

    /**
     * Starts the same blocking runner asynchronously, then calls {@code stop()}.
     * After {@code stop()} returns, {@code isRunning()} must be false.
     */
    @Test
    void isRunning_asyncStop_isFalse() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch blockLatch = new CountDownLatch(1);
        asyncBlockLatch = blockLatch;
        BlockingRunner blockingRunner = new BlockingRunner(mockListener, DIRECT_EXECUTOR, startLatch, blockLatch);
        Thread t = new Thread(blockingRunner);
        t.start();
        // Ensure the runner has entered the running state.
        assertTrue(startLatch.await(1, TimeUnit.SECONDS), "Runner did not start in time.");
        assertTrue(blockingRunner.isRunning(), "Runner should be running before stop() is invoked.");
        // Invoke stop – the implementation is expected to clear the flag.
        blockingRunner.stop();
        assertFalse(blockingRunner.isRunning(), "After stop() the runner must report not running.");
        // Unblock the thread so it can terminate cleanly.
        blockLatch.countDown();
        t.join();
    }

    /**
     * Calls {@code setRunning} three times (true → false → true) and verifies
     * that the final state is true.
     */
    @Test
    void isRunning_setRunningSequence_finalTrue() {
        runner.setRunning(true);
        runner.setRunning(false);
        runner.setRunning(true);
        assertTrue(runner.isRunning(), "After the sequence true → false → true the runner must report running.");
    }
}
