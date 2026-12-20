package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ConsoleAppender_setWithJansi_Test {

    /**
     * Instance under test.
     */
    private ConsoleAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // ConsoleAppender has a public no‑arg constructor.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        appender = null;
    }

    static Stream<Arguments> basicSetterProvider() {
        return Stream.of(Arguments.of(false), Arguments.of(true));
    }

    static Stream<Arguments> transitionSequenceProvider() {
        return Stream.of(// true → false  => false
        Arguments.of(true, false, false), // false → true  => true
        Arguments.of(false, true, true));
    }

    static Stream<Arguments> repeatedCallsProvider() {
        return Stream.of(Arguments.of(new boolean[] { true, true, true }, true), Arguments.of(new boolean[] { false, false, false }, false));
    }

    @Test
    @DisplayName("Default value of withJansi should be false")
    void defaultWithJansiIsFalse() {
        // given – appender created in @BeforeEach
        // when – we query the flag without having called setWithJansi
        boolean actual = appender.isWithJansi();
        // then
        assertFalse(actual, "withJansi should be false by default");
        assertEquals(ConsoleTarget.SystemOut.name(), appender.getTarget(), "Default console target must be SystemOut");
    }

    @Test
    @DisplayName("setWithJansi(true) should make isWithJansi() return true")
    void setWithJansiTrue() {
        // given
        assertFalse(appender.isWithJansi(), "pre‑condition: should start as false");
        // when
        appender.setWithJansi(true);
        // then
        assertTrue(appender.isWithJansi(), "withJansi should be true after setting true");
    }

    @Test
    @DisplayName("setWithJansi(false) should make isWithJansi() return false")
    void setWithJansiFalse() {
        // given
        // put it into true first
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "pre‑condition: should be true before resetting");
        // when
        appender.setWithJansi(false);
        // then
        assertFalse(appender.isWithJansi(), "withJansi should be false after setting false");
    }

    @ParameterizedTest(name = "[{index}] setWithJansi({0}) → isWithJansi() == {0}")
    @MethodSource("basicSetterProvider")
    @DisplayName("setWithJansi(boolean) stores the supplied value and leaves target unchanged")
    void basicSetterBehavior(boolean withJansi) {
        // given – ensure we start from a known state
        // flip to the opposite value first
        appender.setWithJansi(!withJansi);
        assertEquals(!withJansi, appender.isWithJansi(), "Pre‑condition: flag should be opposite of the value we will set");
        // when
        appender.setWithJansi(withJansi);
        // then
        assertEquals(withJansi, appender.isWithJansi(), "Flag must reflect the value passed to setWithJansi");
        assertEquals(ConsoleTarget.SystemOut.name(), appender.getTarget(), "Calling setWithJansi must not change the console target");
    }

    @ParameterizedTest(name = "[{index}] Calls {0} → {1} results in final flag {2}")
    @MethodSource("transitionSequenceProvider")
    @DisplayName("setWithJansi called multiple times reflects the last supplied value")
    void stateTransitionSequence(boolean firstCall, boolean secondCall, boolean expectedFinal) {
        // when – invoke the two calls in order
        appender.setWithJansi(firstCall);
        appender.setWithJansi(secondCall);
        // then
        assertEquals(expectedFinal, appender.isWithJansi(), "Flag must equal the value supplied by the most recent call");
        assertEquals(ConsoleTarget.SystemOut.name(), appender.getTarget(), "Console target must stay unchanged after multiple calls");
    }

    @ParameterizedTest(name = "[{index}] Repeated calls {0} keep flag {1}")
    @MethodSource("repeatedCallsProvider")
    @DisplayName("Idempotence of repeated identical setWithJansi invocations")
    void repeatedCallsIdempotence(boolean[] calls, boolean expected) {
        // when – apply each call in the supplied array
        for (boolean value : calls) {
            appender.setWithJansi(value);
        }
        // then
        assertEquals(expected, appender.isWithJansi(), "After repeated identical calls the flag must equal that value");
        assertEquals(ConsoleTarget.SystemOut.name(), appender.getTarget(), "Console target must remain SystemOut after repeated calls");
    }
}
