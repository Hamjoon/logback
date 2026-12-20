package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.Session;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSessionViaJNDI_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    /**
     * Helper class to hold a toggle sequence and its expected result.
     */
    private static class ArgumentsHolder {

        final boolean[] toggleValues;

        final boolean expectedFinal;

        ArgumentsHolder(boolean[] toggleValues, boolean expectedFinal) {
            this.toggleValues = toggleValues;
            this.expectedFinal = expectedFinal;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < toggleValues.length; i++) {
                sb.append(toggleValues[i]);
                if (i < toggleValues.length - 1)
                    sb.append(", ");
            }
            sb.append("] → ").append(expectedFinal);
            return sb.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Ensure a clean state before each test.
        appender.setSessionViaJNDI(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started (not needed here but good practice).
        appender.stop();
    }

    /**
     * Provides sequences of boolean values to be applied to {@code setSessionViaJNDI}
     * and the expected final state.
     */
    private static Stream<ArgumentsHolder> toggleSequences() {
        return Stream.of(// true → false → true  => final true
        new ArgumentsHolder(new boolean[] { true, false, true }, true), // false → true → false → false => final false
        new ArgumentsHolder(new boolean[] { false, true, false, false }, false), // single true => true
        new ArgumentsHolder(new boolean[] { true }, true), // no toggle (empty array) => default false
        new ArgumentsHolder(new boolean[] {}, false));
    }

    @Test
    @DisplayName("Default value of sessionViaJNDI should be false")
    void defaultSessionViaJNDIIsFalse() {
        assertFalse(appender.isSessionViaJNDI(), "When a new SMTPAppenderBase is created the sessionViaJNDI flag must be false");
    }

    @Test
    @DisplayName("Setter should change sessionViaJNDI to true")
    void setSessionViaJNDITrue() {
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "After calling setSessionViaJNDI(true) the getter must return true");
    }

    @Test
    @DisplayName("Setter should change sessionViaJNDI back to false")
    void setSessionViaJNDIFalse() {
        // first set true
        appender.setSessionViaJNDI(true);
        // then false
        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI(), "After calling setSessionViaJNDI(false) the getter must return false");
    }

    @ParameterizedTest(name = "Toggle sequence {0} results in {1}")
    @MethodSource("toggleSequences")
    @DisplayName("Multiple toggles of sessionViaJNDI should reflect the last setter")
    void multipleToggles(ArgumentsHolder holder) {
        for (boolean value : holder.toggleValues) {
            appender.setSessionViaJNDI(value);
        }
        assertEquals(holder.expectedFinal, appender.isSessionViaJNDI(), "After applying the toggle sequence the final flag state must match the last setter invocation");
    }

    @Test
    @DisplayName("Unrelated configuration setters do not modify sessionViaJNDI")
    void unrelatedSettersDoNotAffectSessionViaJNDI() {
        // Arrange: set a few unrelated properties
        appender.setUsername("alice");
        appender.setPassword("s3cr3t");
        appender.setSMTPHost("mail.example.com");
        // Act & Assert: the flag must remain at its default (false)
        assertFalse(appender.isSessionViaJNDI(), "Changing unrelated properties must not change the default sessionViaJNDI flag");
    }
}