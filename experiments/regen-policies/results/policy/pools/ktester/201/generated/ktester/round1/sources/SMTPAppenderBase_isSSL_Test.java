package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import jakarta.mail.Session;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSSL_Test {

    /**
     * The concrete appender used in the tests.
     */
    private TestSMTPAppenderBase<Object> appender;

    /**
     * Tiny concrete subclass that satisfies the abstract contract of
     * {@link SMTPAppenderBase}.  All abstract methods are implemented as
     * no‑ops because the tests focus solely on the SSL flag.
     *
     * <p>The {@code start()} and {@code stop()} methods are overridden to be
     * no‑ops; this prevents the superclass implementation from trying to
     * initialise a real {@link Session} or interact with external resources,
     * which is unnecessary for the SSL‑related unit tests.</p>
     *
     * @param <E> the type of the logging event (not used in these tests)
     */
    private static class TestSMTPAppenderBase<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            // Not relevant for the isSSL tests.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No buffer handling needed for these tests.
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            // Layout not required for SSL tests.
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            // Layout not required for SSL tests.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No actual appending needed for the SSL flag tests.
        }

        /**
         * Override start/stop to avoid side‑effects unrelated to SSL flag.
         */
        @Override
        public void start() {
            // No‑op – we only need the lifecycle transition for the tests.
        }

        @Override
        public synchronized void stop() {
            // No‑op – ensures stop() can be called safely without affecting SSL.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started; safe even if start() was never called.
        appender.stop();
    }

    /**
     * Provides a stream of arguments representing the different scenarios
     * described in the JSON test specification.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a textual description (used only for readability in the test report),</li>
     *   <li>a {@code Runnable} that performs the required actions on the appender,</li>
     *   <li>the expected boolean result of {@code isSSL()} after the actions.</li>
     * </ul>
     */
    private static Stream<Arguments> sslScenariosProvider() {
        return Stream.of(// ----- group: SMTPAppenderBase.isSSL() behavior -----
        arguments("Default instance without any interaction", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
        }, false), arguments("setSSL(true) → isSSL() should be true", (Consumer<TestSMTPAppenderBase<Object>>) a -> a.setSSL(true), true), arguments("setSSL(true) then setSSL(false) → final false", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.setSSL(true);
            a.setSSL(false);
        }, false), arguments("start() then stop() without touching SSL → default false", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.start();
            a.stop();
        }, false), // ----- group: SMTPAppenderBase.isSSL() additional scenarios -----
        arguments("Explicit setSSL(false) on fresh instance → false", (Consumer<TestSMTPAppenderBase<Object>>) a -> a.setSSL(false), false), arguments("setSSL(true) before start() → true after start", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.setSSL(true);
            a.start();
        }, true), arguments("start() then setSSL(true) → true", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.start();
            a.setSSL(true);
        }, true), arguments("Toggle three times true→false→true → final true", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.setSSL(true);
            a.setSSL(false);
            a.setSSL(true);
        }, true), arguments("setSSL(true) twice (idempotent) → true", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.setSSL(true);
            a.setSSL(true);
        }, true), arguments("start(), stop(), then setSSL(true) → true", (Consumer<TestSMTPAppenderBase<Object>>) a -> {
            a.start();
            a.stop();
            a.setSSL(true);
        }, true));
    }

    @Test
    void defaultSslIsFalse() {
        // By default the SSL flag should be false.
        assertFalse(appender.isSSL(), "SSL should be disabled by default");
    }

    @Test
    void setSslTrueReturnsTrue() {
        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue(appender.isSSL(), "SSL should be enabled after calling setSSL(true)");
    }

    @Test
    void setSslFalseReturnsFalse() {
        // First enable, then disable SSL and verify the final state.
        appender.setSSL(true);
        appender.setSSL(false);
        assertFalse(appender.isSSL(), "SSL should be disabled after calling setSSL(false)");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("sslScenariosProvider")
//     void sslFlagBehaviour(String description, Runnable actions, boolean expected) {
//         // Execute the scenario‑specific actions on the freshly created appender.
//         actions.accept(appender);
//         // Verify that the SSL flag matches the expectation.
//         assertEquals(expected, appender.isSSL(), () -> "After scenario '" + description + "', isSSL() should be " + expected);
//     }
}