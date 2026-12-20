package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSessionViaJNDI_Test {

    /**
     * Instance of a concrete subclass used for the tests.
     */
    private TestSMTPAppenderBase<String> appender;

    /**
     * Simple concrete subclass that satisfies the abstract contract.
     */
    private static class TestSMTPAppenderBase<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        appender = null;
    }

    /**
     * Supplies the arguments for {@link #setSessionViaJNDI_variousScenarios}.
     *
     * The data mirrors the JSON test cases:
     * <ul>
     *   <li>default (no calls) → false</li>
     *   <li>set true → true</li>
     *   <li>set false → false</li>
     *   <li>set true twice → true</li>
     *   <li>set true then false → false</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> sessionViaJNDIProvider() {
        return Stream.of(// 1. Default value without any setter invocation
        Arguments.of(List.of(), false, "Default value (no setter called) should be false"), // 2. Set true once
        Arguments.of(List.of(true), true, "Single call setSessionViaJNDI(true) should result in true"), // 3. Set false once (explicit)
        Arguments.of(List.of(false), false, "Single call setSessionViaJNDI(false) should result in false"), // 4. Call true twice consecutively
        Arguments.of(List.of(true, true), true, "Calling setSessionViaJNDI(true) twice should keep true"), // 5. Toggle: true then false
        Arguments.of(List.of(true, false), false, "Calling true then false should end with false"));
    }

    @Test
    void setSessionViaJNDI_shouldEnableWhenTrue() {
        // given
        assertFalse(appender.isSessionViaJNDI(), "Pre‑condition: default should be false");
        // when
        appender.setSessionViaJNDI(true);
        // then
        assertTrue(appender.isSessionViaJNDI(), "SessionViaJNDI flag should be true after setting it");
    }

    @Test
    void setSessionViaJNDI_shouldDisableWhenFalse() {
        // given
        // make sure it starts as true
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "Pre‑condition: flag should be true before resetting");
        // when
        appender.setSessionViaJNDI(false);
        // then
        assertFalse(appender.isSessionViaJNDI(), "SessionViaJNDI flag should be false after resetting it");
    }

    /**
     * Executes a series of {@code setSessionViaJNDI} calls and verifies that
     * the final state matches the expected value.
     *
     * @param calls          ordered list of boolean values to pass to the setter
     * @param expectedResult the expected result of {@link #isSessionViaJNDI()}
     * @param description    a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sessionViaJNDIProvider")
    void setSessionViaJNDI_variousScenarios(List<Boolean> calls, boolean expectedResult, String description) {
        // Ensure a clean start for each parameterized execution.
        assertFalse(appender.isSessionViaJNDI(), "Default value must be false before any calls");
        // Apply each call in order.
        for (Boolean value : calls) {
            appender.setSessionViaJNDI(value);
        }
        // Verify the final state.
        assertEquals(expectedResult, appender.isSessionViaJNDI(), "Final state after calls " + calls + " should be " + expectedResult);
    }
}