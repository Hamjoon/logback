import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_setRunning_Test {

    /**
     * Mocked {@link ServerListener} – not used by the tests but required for construction.
     */
    @Mock
//     ServerListener<MockClient> mockListener;

    /**
     * Mocked {@link Executor} – not used by the tests but required for construction.
     */
    @Mock
    Executor mockExecutor;

    /**
     * The concrete runner used in the tests.
     */
    private TestableConcurrentServerRunner runner;

    /**
     * Simple concrete implementation of {@link ConcurrentServerRunner} that
     * provides the abstract {@code configureClient} method and a public
     * wrapper around the protected {@code setRunning} method.
     */
//     private static class TestableConcurrentServerRunner extends ConcurrentServerRunner<MockClient> {

//         TestableConcurrentServerRunner(ServerListener<MockClient> listener, Executor executor) {
            super(listener, executor);
        }

//         @Override
//         protected void configureClient(MockClient client) {
//             // No special configuration needed for these tests.
//         }

        /**
         * Public delegate that simply forwards to the protected {@code setRunning}
         * implementation in the superclass.
         *
         * @param running the desired running state
         */
//         public void invokeSetRunning(boolean running) {
//             super.setRunning(running);
//         }
    }

    /**
     * Minimal {@link Client} implementation used solely for type compatibility.
     */
//     class MockClient implements Client {

//         @Override
//         public void close() {
//             // No‑op for testing
//         }

//         @Override
//         public void run() {
//             // No‑op; the runner never actually starts this client in the tests.
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mocks are injected by MockitoExtension, we just need an instance.
        runner = new TestableConcurrentServerRunner(mockListener, mockExecutor);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release for this lightweight test.
        runner = null;
    }

//     @Test
//     void setRunning_toTrue_setsIsRunningTrue() {
//         // pre‑condition
//         assertFalse(runner.isRunning(), "Runner should start in non‑running state");
//         // act
//         runner.invokeSetRunning(true);
//         // assert
//         assertTrue(runner.isRunning(), "Runner should report running after setRunning(true)");
//     }

//     @Test
//     void setRunning_toFalse_setsIsRunningFalse() {
//         // arrange – first put the runner into a running state
//         runner.invokeSetRunning(true);
//         assertTrue(runner.isRunning(), "Runner must be running before we set it to false");
//         // act
//         runner.invokeSetRunning(false);
//         // assert
//         assertFalse(runner.isRunning(), "Runner should report not running after setRunning(false)");
//     }

//     @Test
//     void setRunning_toggleMultipleTimes_behavesConsistently() {
//         // toggle sequence: false → true → false → true
//         boolean[] sequence = new boolean[] { true, false, true, false, true };
//         // initial state
//         boolean expected = false;
//         for (boolean next : sequence) {
//             runner.invokeSetRunning(next);
//             expected = next;
//             assertEquals(expected, runner.isRunning(), "Runner running flag should match the last value passed to setRunning");
//         }
//     }

//     @ParameterizedTest(name = "setRunning({0}) should make isRunning() return {0}")
//     @CsvSource({ "true", "false" })
//     void setRunning_simpleValues(boolean value) {
//         // pre‑condition: runner starts non‑running
//         assertFalse(runner.isRunning(), "Runner should start in non‑running state");
//         // act
//         runner.invokeSetRunning(value);
//         // assert
//         assertEquals(value, runner.isRunning(), "Runner running flag must match the value passed to setRunning");
//     }

//     @ParameterizedTest(name = "Calling setRunning({0}) twice should keep isRunning() = {0}")
//     @CsvSource({ "true", "false" })
//     void setRunning_multipleCallsSameValue(boolean value) {
//         // first call
//         runner.invokeSetRunning(value);
//         assertEquals(value, runner.isRunning(), "After first call the flag must be " + value);
//         // second call with the same value
//         runner.invokeSetRunning(value);
//         assertEquals(value, runner.isRunning(), "After second call the flag must still be " + value);
//     }

//     @Test
//     void setRunning_toggleSequence_behavesConsistently() {
//         // sequence: true → false → true → false → true
//         boolean[] sequence = new boolean[] { true, false, true, false, true };
//         // initial state (runner.isRunning() == false)
//         boolean expected = false;
//         for (boolean next : sequence) {
//             runner.invokeSetRunning(next);
//             expected = next;
//             assertEquals(expected, runner.isRunning(), "Runner running flag should match the last value passed to setRunning");
//         }
//     }

    @Test
    void setRunning_concurrentAccess_noException() throws Exception {
        final int threadCount = 10;
        // alternating true/false values for each thread
        final boolean[] values = new boolean[] { true, false, true, false, true, false, true, false, true, false };
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>(threadCount);
        // submit tasks that invoke setRunning with the predetermined values
        for (int i = 0; i < threadCount; i++) {
            final boolean val = values[i];
            futures.add(executorService.submit(() -> runner.invokeSetRunning(val)));
        }
        // wait for all tasks and propagate any exception
        for (Future<?> f : futures) {
            assertDoesNotThrow(() -> {
                f.get();
            }, "setRunning should not throw when accessed concurrently");
        }
        // clean up the executor
        executorService.shutdownNow();
        assertTrue(executorService.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in a timely manner");
        // No specific final state assertion – the purpose is to ensure no exception.
    }
}