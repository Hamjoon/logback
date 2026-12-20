package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setAsynchronousSending_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Returning null is acceptable for the purpose of this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Returning null is acceptable for the purpose of this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
        }
        // The remaining protected methods are inherited unchanged; they are not needed
        // for the unit‑test of {@code setAsynchronousSending}.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The default value of the field is defined in the base class (true)
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        appender = null;
    }

    /**
     * Supplies the combinations described in the JSON test‑case definition.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the value to pass to {@code setAsynchronousSending}</li>
     *   <li>the expected result of {@code isAsynchronousSending()}</li>
     *   <li>a short description for readability (used only in the test name)</li>
     * </ul>
     */
    static Stream<Arguments> asynchronousSendingProvider() {
        return Stream.of(// Explicitly enable – should be true
        Arguments.of(true, true, "Explicitly enable asynchronous sending"), // Explicitly disable – should be false
        Arguments.of(false, false, "Explicitly disable asynchronous sending"), // Default (no setter) – true (handled in a separate test)
        // Idempotent true – still true
        Arguments.of(true, true, "Idempotent set to true when already true"), // Idempotent false – still false (need a pre‑condition)
        Arguments.of(false, false, "Idempotent set to false when already false"));
    }

    @Test
    @DisplayName("Default asynchronousSending flag should be true")
    void defaultAsynchronousSendingIsTrue() {
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be enabled by default");
    }

    @Test
    @DisplayName("setAsynchronousSending(false) disables asynchronous sending")
    void setAsynchronousSendingToFalse() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Asynchronous sending should be disabled after setting false");
    }

    @Test
    @DisplayName("setAsynchronousSending(true) enables asynchronous sending")
    void setAsynchronousSendingToTrue() {
        // First turn it off to ensure the change is observable
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Pre‑condition: asynchronous sending should be false");
        // Now enable it again
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be enabled after setting true");
    }

    @Test
    @DisplayName("Repeated calls with the same value leave the flag unchanged")
    void repeatedCallsDoNotToggle() {
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Flag should remain true after setting true again");
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Flag should still be true after another true assignment");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Flag should become false after setting false");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Flag should still be false after another false assignment");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("asynchronousSendingProvider")
    @DisplayName("Parameterized verification of setAsynchronousSending / isAsynchronousSending")
    void parameterizedSetAsynchronousSending(boolean input, boolean expected, String description) {
        // For the idempotent‑false case we must first make the flag false,
        // otherwise the default true would make the expectation incorrect.
        if (!input && !appender.isAsynchronousSending()) {
            // already false – nothing to do
        } else if (!input) {
            // make it false once before the actual test step
            appender.setAsynchronousSending(false);
        }
        // Apply the value under test
        appender.setAsynchronousSending(input);
        // Verify the getter reflects the same state
        assertEquals(expected, appender.isAsynchronousSending(), "After setAsynchronousSending(" + input + ") the getter should return " + expected);
    }

    @Test
    @DisplayName("Flag value persists after start() and stop()")
    void flagPersistsAcrossLifecycle() {
        // Set to false and verify pre‑condition
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Pre‑condition: flag should be false before lifecycle actions");
        // Start and stop the appender – these methods are defined in AppenderBase
        // and do not depend on external resources for this simple flag test.
        appender.start();
        appender.stop();
        // The flag must still be false after the lifecycle transition.
        assertFalse(appender.isAsynchronousSending(), "Flag should remain false after start() and stop()");
    }
}