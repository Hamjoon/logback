package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSessionViaJNDI_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract {@code SMTPAppenderBase}.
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
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        appender = null;
    }

    /**
     * Supplies toggle sequences for the {@code isSessionViaJNDI_toggleSequence} group.
     *
     * Each {@code Object[]} contains:
     *   - firstSet  : Boolean – first call to {@code setSessionViaJNDI}
     *   - secondSet : Boolean – second call
     *   - thirdSet  : Boolean – third call
     *   - expected  : Boolean – expected result after the three calls
     */
    private static Stream<Object[]> toggleSequenceProvider() {
        return Stream.of(new Object[] { true, false, true, true }, new Object[] { false, true, false, false });
    }

    @Test
    void defaultSessionViaJNDI_isFalse() {
        // GIVEN a freshly created appender (setup in @BeforeEach)
        // WHEN we query the flag
        boolean result = appender.isSessionViaJNDI();
        // THEN it should be false by default
        assertFalse(result, "sessionViaJNDI should be false before any configuration");
    }

    @Test
    void setSessionViaJNDI_trueReflectsInGetter() {
        // GIVEN an appender
        // WHEN we enable the flag
        appender.setSessionViaJNDI(true);
        // THEN the getter must return true
        assertTrue(appender.isSessionViaJNDI(), "sessionViaJNDI should be true after calling setSessionViaJNDI(true)");
    }

    @Test
    void setSessionViaJNDI_falseReflectsInGetter() {
        // GIVEN an appender with the flag previously set to true
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "pre‑condition failed");
        // WHEN we disable the flag
        appender.setSessionViaJNDI(false);
        // THEN the getter must return false
        assertFalse(appender.isSessionViaJNDI(), "sessionViaJNDI should be false after calling setSessionViaJNDI(false)");
    }

    @ParameterizedTest(name = "[{index}] toggle sequence: {0} → {1} → {2} => expected {3}")
    @MethodSource("toggleSequenceProvider")
    void isSessionViaJNDI_toggleSequence(Boolean firstSet, Boolean secondSet, Boolean thirdSet, Boolean expected) {
        // GIVEN a fresh appender (handled by @BeforeEach)
        // Apply the three toggles in order
        appender.setSessionViaJNDI(firstSet);
        appender.setSessionViaJNDI(secondSet);
        appender.setSessionViaJNDI(thirdSet);
        // WHEN we query the flag
        boolean actual = appender.isSessionViaJNDI();
        // THEN it must match the expected final state
        assertEquals(expected, actual, String.format("After toggling %s → %s → %s, expected isSessionViaJNDI() to be %s", firstSet, secondSet, thirdSet, expected));
    }
}
