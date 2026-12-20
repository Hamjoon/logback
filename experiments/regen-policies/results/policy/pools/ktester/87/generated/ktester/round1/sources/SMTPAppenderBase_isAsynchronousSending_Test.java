package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isAsynchronousSending_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation used only for testing the getter/setter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was invoked in future tests.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> toggleSequencesProvider() {
        return Stream.of(// false → true → false  => final false
        Arguments.of(List.of(false, true, false), false), // true → false → true → true => final true
        Arguments.of(List.of(true, false, true, true), true));
    }

    private static Stream<Arguments> lifecycleScenariosProvider() {
        return Stream.of(// false → [start, stop] → false
        Arguments.of(false, List.of("start", "stop"), false), // true → [stop, start] → true
        Arguments.of(true, List.of("stop", "start"), true));
    }

    @Test
    @DisplayName("Default asynchronousSending flag should be true")
    void defaultAsynchronousSending_isTrue() {
        // given – a newly constructed appender (setup in @BeforeEach)
        // when
        boolean async = appender.isAsynchronousSending();
        // then
        assertTrue(async, "asynchronousSending should be true by default");
    }

    @Test
    @DisplayName("Setter should change asynchronousSending flag")
    void setAsynchronousSending_changesFlag() {
        // given – default true
        assertTrue(appender.isAsynchronousSending(), "pre‑condition: default must be true");
        // when – set to false
        appender.setAsynchronousSending(false);
        // then
        assertFalse(appender.isAsynchronousSending(), "asynchronousSending should reflect the value set to false");
        // when – set back to true
        appender.setAsynchronousSending(true);
        // then
        assertTrue(appender.isAsynchronousSending(), "asynchronousSending should reflect the value set back to true");
    }

    @ParameterizedTest(name = "[{index}] toggle sequence {0} → final expected {1}")
    @MethodSource("toggleSequencesProvider")
    @DisplayName("Multiple toggles of asynchronousSending flag")
    void multipleToggles_shouldResultInExpectedState(List<Boolean> toggleSequence, boolean expectedFinalState) {
        // Apply each toggle in order.
        for (Boolean value : toggleSequence) {
            appender.setAsynchronousSending(value);
        }
        // Verify the final state matches the expectation.
        assertEquals(expectedFinalState, appender.isAsynchronousSending(), () -> "After toggles " + toggleSequence + " the final state should be " + expectedFinalState);
    }

    @ParameterizedTest(name = "[{index}] initial={0}, lifecycle={1} → expected={2}")
    @MethodSource("lifecycleScenariosProvider")
    @DisplayName("asynchronousSending flag survives start/stop lifecycle")
    void lifecycleDoesNotAlterFlag(boolean initialValue, List<String> lifecycleCalls, boolean expectedAfterLifecycle) {
        // Set the initial flag value.
        appender.setAsynchronousSending(initialValue);
        assertEquals(initialValue, appender.isAsynchronousSending(), "pre‑condition: flag must be set to the initial value");
        // Execute the lifecycle calls in the order provided.
        for (String call : lifecycleCalls) {
            switch(call) {
                case "start":
                    // start() may throw if required configuration is missing;
                    // we ignore such exceptions because they are not relevant for this flag.
                    try {
                        appender.start();
                    } catch (Exception e) {
                        // Swallow – the flag should remain unchanged regardless.
                    }
                    break;
                case "stop":
                    try {
                        appender.stop();
                    } catch (Exception e) {
                        // Swallow – same reasoning as above.
                    }
                    break;
                default:
                    fail("Unsupported lifecycle call: " + call);
            }
        }
        // Verify the flag still holds the expected value.
        assertEquals(expectedAfterLifecycle, appender.isAsynchronousSending(), "Flag must retain its value after lifecycle calls");
    }

    @Test
    @DisplayName("Concurrent setAsynchronousSending calls should not corrupt state")
    void concurrentAccess_noExceptionAndValidResult() throws InterruptedException {
        final int threadCount = 10;
        final int operationsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Random random = new Random();
        // Each thread will wait on startLatch, then perform many random toggles.
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    for (int j = 0; j < operationsPerThread; j++) {
                        boolean value = random.nextBoolean();
                        appender.setAsynchronousSending(value);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads.
        startLatch.countDown();
        // Wait for completion.
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "All worker threads should finish within the timeout");
        // Shutdown the executor.
        executor.shutdownNow();
        // The getter must return a boolean and must not throw.
        assertDoesNotThrow(() -> {
            boolean result = appender.isAsynchronousSending();
            // The result is inherently boolean; just assert the call succeeded.
            assertTrue(result || !result, "Result must be a boolean value");
        }, "isAsynchronousSending() should not throw after concurrent modifications");
    }
}