package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setAsynchronousSending_Test {

    private SMTPAppenderBase<Object> appender;

    /**
     * Concrete implementation of the abstract SMTPAppenderBase for testing purposes.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The default value of asynchronousSending in the base class is true,
        // but we do not start the appender because start() may try to access
        // external resources (mail session, etc.).
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender reference is cleared between tests.
        appender = null;
    }

    /**
     * Provides test data for the various scenarios described in the JSON file.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>first call value (boolean)</li>
     *   <li>second call value (Boolean, may be {@code null} when only one call is needed)</li>
     *   <li>expected final flag value</li>
     *   <li>description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> asyncSendingScenarios() {
        return Stream.of(// default already covered – not needed here
        org.junit.jupiter.params.provider.Arguments.of(true, null, true, "explicit true after default true"), org.junit.jupiter.params.provider.Arguments.of(false, null, false, "explicit false"), org.junit.jupiter.params.provider.Arguments.of(false, false, false, "idempotent false → false"), org.junit.jupiter.params.provider.Arguments.of(true, true, true, "idempotent true → true"), org.junit.jupiter.params.provider.Arguments.of(false, true, true, "toggle false → true"), org.junit.jupiter.params.provider.Arguments.of(true, false, false, "toggle true → false"));
    }

    /**
     * Helper that uses reflection to read the protected {@code asynchronousSendingFuture}
     * field. The field is expected to be {@code null} before the appender is started.
     */
    private static java.util.concurrent.Future<?> getAsyncFuture(SMTPAppenderBase<?> appender) {
        try {
            Field f = SMTPAppenderBase.class.getDeclaredField("asynchronousSendingFuture");
            f.setAccessible(true);
            //noinspection unchecked
            return (java.util.concurrent.Future<?>) f.get(appender);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access asynchronousSendingFuture via reflection", e);
        }
    }

    @Test
    void defaultAsynchronousSendingIsTrue() {
        // The field is initialised to true in the base class.
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be true by default");
    }

    @Test
    void setAsynchronousSendingToFalse() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Asynchronous sending should be false after setting to false");
    }

    @Test
    void setAsynchronousSendingBackToTrue() {
        // Change to false first to ensure the setter really toggles the value.
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Asynchronous sending should be false after first change");
        // Now set it back to true.
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be true after setting back to true");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("asyncSendingScenarios")
    void asyncSendingToggleAndIdempotence(boolean firstValue, Boolean secondValue, boolean expectedFinal, String description) {
        // first call
        appender.setAsynchronousSending(firstValue);
        assertEquals(firstValue, appender.isAsynchronousSending(), "After first setAsynchronousSending(" + firstValue + ")");
        // optional second call (used for idempotence / toggle tests)
        if (secondValue != null) {
            appender.setAsynchronousSending(secondValue);
            assertEquals(secondValue, appender.isAsynchronousSending(), "After second setAsynchronousSending(" + secondValue + ")");
        }
        // final assertion – the flag must match the expected final state
        assertEquals(expectedFinal, appender.isAsynchronousSending(), "Final asynchronousSending flag does not match expectation");
    }

    @Test
    void asyncSendingDoesNotAffectUsername() {
        // Pre‑condition: username is null by default
        assertNull(appender.getUsername(), "Username should be null before test");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Flag should be false after setter");
        // Verify that username stayed untouched
        assertNull(appender.getUsername(), "Username must remain null after changing asynchronousSending");
    }

    @Test
    void asyncSendingDoesNotAffectPassword() {
        // Pre‑condition: password is null by default
        assertNull(appender.getPassword(), "Password should be null before test");
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Flag should be true after setter");
        // Verify that password stayed untouched
        assertNull(appender.getPassword(), "Password must remain null after changing asynchronousSending");
    }

    @Test
    void asyncSendingFutureRemainsNullWhenSettingTrueBeforeStart() {
        // Ensure the future is null before any interaction
        assertNull(getAsyncFuture(appender), "Future should be null before any setter call");
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Flag should be true after setter");
        // The setter must not create a Future – the appender is not started yet.
        assertNull(getAsyncFuture(appender), "asynchronousSendingFuture must remain null after setAsynchronousSending(true)");
    }

    @Test
    void asyncSendingFutureRemainsNullWhenSettingFalseBeforeStart() {
        // Ensure the future is null before any interaction
        assertNull(getAsyncFuture(appender), "Future should be null before any setter call");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Flag should be false after setter");
        // The setter must not create a Future – the appender is not started yet.
        assertNull(getAsyncFuture(appender), "asynchronousSendingFuture must remain null after setAsynchronousSending(false)");
    }
}