package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class OnPrintStreamStatusListenerBase_setRetrospective_Test {

    private TestListener listener;

    /**
     * Simple concrete subclass used only for testing the base‑class logic.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final java.io.PrintStream ps;

        TestListener(java.io.PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected java.io.PrintStream getPrintStream() {
            return ps;
        }

        // The abstract methods that are not relevant for this test are given
        // trivial implementations.
        @Override
        public void addStatusEvent(Status status) {
            /* no‑op */
        }

        @Override
        public String getPrefix() {
            return prefix;
        }

        @Override
        public long getRetrospective() {
            return retrospectiveThresold;
        }

        @Override
        public boolean isResetResistant() {
            return resetResistant;
        }

        @Override
        public boolean isStarted() {
            return isStarted;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use System.out as a harmless PrintStream – the stream is never written to
        // by the tests that focus solely on the retrospective logic.
        listener = new TestListener(System.out);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help the garbage collector; not strictly needed.
        listener = null;
    }

    static Stream<Arguments> basicValuesProvider() {
        return Stream.of(// default constant
        Arguments.of(300L, 300L), // zero
        Arguments.of(0L, 0L), // negative
        Arguments.of(-1L, -1L), // typical positive
        Arguments.of(123456789L, 123456789L), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
    }

    static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(// -9223372036854775808
        Arguments.of(Long.MIN_VALUE), // -(Long.MAX_VALUE)
        Arguments.of(-9223372036854775807L));
    }

    @Test
    @DisplayName("Default retrospective value is the constant DEFAULT_RETROSPECTIVE")
    void defaultRetrospectiveIsConstant() {
        // given – a freshly created listener (setup in @BeforeEach)
        // when – we query the retrospective value without having called setRetrospective
        long actual = listener.getRetrospective();
        // then – it must equal the class constant
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, actual, "The default retrospective threshold should match the defined constant");
    }

    @Test
    @DisplayName("setRetrospective updates the retrospective threshold")
    void setRetrospectiveUpdatesValue() {
        // given
        long newThreshold = 1234L;
        // when
        listener.setRetrospective(newThreshold);
        // then
        assertEquals(newThreshold, listener.getRetrospective(), "setRetrospective should store the supplied value");
    }

    @Test
    @DisplayName("setRetrospective accepts zero and negative values")
    void setRetrospectiveAcceptsZeroAndNegative() {
        // zero
        listener.setRetrospective(0L);
        assertEquals(0L, listener.getRetrospective(), "Zero should be accepted as a valid retrospective threshold");
        // negative
        long negative = -500L;
        listener.setRetrospective(negative);
        assertEquals(negative, listener.getRetrospective(), "Negative values should be stored unchanged");
    }

    /**
     * Group: setRetrospective - basic values
     */
    @ParameterizedTest(name = "[{index}] retrospective={0}")
    @MethodSource("basicValuesProvider")
    void basicValues(long input, long expected) {
        listener.setRetrospective(input);
        assertEquals(expected, listener.retrospectiveThresold, () -> "retrospectiveThresold should be " + expected);
    }

    /**
     * Group: setRetrospective - successive calls
     */
    @Test
    @DisplayName("Two successive calls overwrite previous value")
    void successiveCalls() {
        listener.setRetrospective(100L);
        assertEquals(100L, listener.retrospectiveThresold, "First call should set value to 100");
        listener.setRetrospective(200L);
        assertEquals(200L, listener.retrospectiveThresold, "Second call should overwrite with 200");
    }

    @Test
    @DisplayName("Two successive calls with identical values keep the same value")
    void successiveCallsSameValue() {
        listener.setRetrospective(500L);
        listener.setRetrospective(500L);
        assertEquals(500L, listener.retrospectiveThresold, "Value should remain 500 after identical second call");
    }

    /**
     * Group: setRetrospective - interaction with other fields
     */
    @Test
    @DisplayName("Setting retrospective must not modify unrelated fields")
    void doesNotAffectOtherFields() {
        // pre‑condition: ensure defaults
        assertFalse(listener.isStarted);
        assertFalse(listener.resetResistant);
        assertNull(listener.prefix);
        listener.setRetrospective(250L);
        assertEquals(250L, listener.retrospectiveThresold);
        assertFalse(listener.isStarted, "isStarted must stay false");
        assertFalse(listener.resetResistant, "resetResistant must stay false");
        assertNull(listener.prefix, "prefix must stay null");
    }

    /**
     * Group: setRetrospective - extreme values
     */
    @ParameterizedTest(name = "[{index}] retrospective={0}")
    @MethodSource("extremeValuesProvider")
    void extremeValues(long input) {
        listener.setRetrospective(input);
        assertEquals(input, listener.retrospectiveThresold, () -> "retrospectiveThresold should store extreme value " + input);
    }

    /**
     * Group: setRetrospective - after lifecycle changes
     */
    @Test
    @DisplayName("setRetrospective after start() leaves isStarted true")
    void setAfterStart() {
        // should set isStarted = true
        listener.start();
        assertTrue(listener.isStarted, "Listener must be started before setting retrospective");
        listener.setRetrospective(400L);
        assertEquals(400L, listener.retrospectiveThresold);
        assertTrue(listener.isStarted, "isStarted flag must remain true after setRetrospective");
    }

    @Test
    @DisplayName("setRetrospective after stop() leaves isStarted false")
    void setAfterStop() {
        // bring to started state first
        listener.start();
        // now isStarted should be false
        listener.stop();
        assertFalse(listener.isStarted, "Listener must be stopped before setting retrospective");
        listener.setRetrospective(250L);
        assertEquals(250L, listener.retrospectiveThresold);
        assertFalse(listener.isStarted, "isStarted flag must remain false after setRetrospective");
    }

    /**
     * Group: setRetrospective - with other fields set
     */
    @Test
    @DisplayName("Other fields remain untouched when setRetrospective is called")
    void otherFieldsRemainUnchanged() {
        listener.setPrefix("testPrefix");
        listener.setResetResistant(true);
        // ensure listener is not started
        assertFalse(listener.isStarted);
        listener.setRetrospective(123L);
        assertEquals(123L, listener.retrospectiveThresold);
        assertEquals("testPrefix", listener.prefix);
        assertTrue(listener.resetResistant);
        assertFalse(listener.isStarted);
    }

    /**
     * Group: setRetrospective - multiple successive calls
     */
    @Test
    @DisplayName("Three successive calls – last one wins")
    void threeSuccessiveCalls() {
        listener.setRetrospective(10L);
        assertEquals(10L, listener.retrospectiveThresold);
        listener.setRetrospective(20L);
        assertEquals(20L, listener.retrospectiveThresold);
        listener.setRetrospective(30L);
        assertEquals(30L, listener.retrospectiveThresold);
    }
}
