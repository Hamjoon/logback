package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isAsynchronousSending_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not used in these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not used in these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was called
        // by future extensions of this test class.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> idempotentTrueProvider() {
        return Stream.of(Arguments.of(new boolean[] { true, true }, true));
    }

    private static Stream<Arguments> idempotentFalseProvider() {
        return Stream.of(Arguments.of(new boolean[] { false, false }, false));
    }

    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(Arguments.of(new boolean[] { false, true, false }, false));
    }

    private void applySetSequence(boolean[] sequence) {
        for (boolean value : sequence) {
            appender.setAsynchronousSending(value);
        }
    }

    @Test
    void defaultAsynchronousSendingIsTrue() {
        // Given – a newly created appender (setup in @BeforeEach)
        // When
        boolean result = appender.isAsynchronousSending();
        // Then
        assertTrue(result, "asynchronousSending should be true by default");
    }

    @Test
    void setAsynchronousSendingToFalse() {
        // Given
        appender.setAsynchronousSending(false);
        // When
        boolean result = appender.isAsynchronousSending();
        // Then
        assertFalse(result, "asynchronousSending should reflect the value set via setAsynchronousSending");
    }

    @Test
    void setAsynchronousSendingBackToTrue() {
        // Given
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "pre‑condition check");
        // When
        appender.setAsynchronousSending(true);
        boolean result = appender.isAsynchronousSending();
        // Then
        assertTrue(result, "asynchronousSending should be true after being set to true");
    }

    @ParameterizedTest(name = "{index} => sequence={0}, expected={1}")
    @MethodSource("idempotentTrueProvider")
    void isAsynchronousSending_idempotentTrue(boolean[] sequence, boolean expected) {
        applySetSequence(sequence);
        assertEquals(expected, appender.isAsynchronousSending(), "After idempotent true sequence the flag should be true");
    }

    @ParameterizedTest(name = "{index} => sequence={0}, expected={1}")
    @MethodSource("idempotentFalseProvider")
    void isAsynchronousSending_idempotentFalse(boolean[] sequence, boolean expected) {
        applySetSequence(sequence);
        assertEquals(expected, appender.isAsynchronousSending(), "After idempotent false sequence the flag should be false");
    }

    @ParameterizedTest(name = "{index} => sequence={0}, expected={1}")
    @MethodSource("toggleSequenceProvider")
    void isAsynchronousSending_toggleSequence(boolean[] sequence, boolean expected) {
        applySetSequence(sequence);
        assertEquals(expected, appender.isAsynchronousSending(), "Final value after toggle sequence should match the last set operation");
    }

    @Test
    void isAsynchronousSending_afterStart() {
        // Given: set flag to false before start()
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "pre‑condition check");
        // When: start the appender
        appender.start();
        // Then: flag must remain unchanged
        assertFalse(appender.isAsynchronousSending(), "asynchronousSending should stay false after start()");
    }

    @Test
    void isAsynchronousSending_afterStop() {
        // Given: set flag to true before stop()
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "pre‑condition check");
        // When: stop the appender
        appender.stop();
        // Then: flag must remain unchanged
        assertTrue(appender.isAsynchronousSending(), "asynchronousSending should stay true after stop()");
    }

    @Test
    void isAsynchronousSending_threadSafety() throws InterruptedException {
        // Two threads: first sets true, second sets false
        CountDownLatch firstDone = new CountDownLatch(1);
        Thread t1 = new Thread(() -> {
            appender.setAsynchronousSending(true);
            // signal that first write is done
            firstDone.countDown();
        });
        Thread t2 = new Thread(() -> {
            try {
                // Ensure t2 runs after t1 finished
                firstDone.await();
            } catch (InterruptedException ignored) {
            }
            appender.setAsynchronousSending(false);
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        // The last write (false) should be visible
        assertFalse(appender.isAsynchronousSending(), "After sequential thread writes, the final flag value should be false");
    }
}