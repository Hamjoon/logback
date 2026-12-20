package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mockStatic;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Action_atLine_Test {

    private TestAction testAction;

    @Mock
    private SaxEventInterpretationContext mockIntercon;

    /**
     * Concrete subclass used only for testing the protected members of {@link Action}.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testAction = new TestAction();
    }

    private static Stream<Arguments> provideLineNumbers() {
        return Stream.of(Arguments.of(1, "At line 1"), Arguments.of(0, "At line 0"), Arguments.of(-5, "At line -5"), Arguments.of(Integer.MAX_VALUE, "At line 2147483647"));
    }

    @Test
    void atLine_returnsFormattedStringWithLineNumber() {
        // GIVEN: the static method Action.getLineNumber will return a known value.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockIntercon)).thenReturn(42);
            // WHEN: calling the protected atLine method.
            String result = testAction.atLine(mockIntercon);
            // THEN: the result should contain the line number supplied by the mock.
            assertEquals("At line 42", result);
        }
    }

    /**
     * Parameterized test that checks the string returned by {@code atLine}
     * for a variety of line numbers, including edge cases.
     *
     * @param lineNumber the line number that the static {@code getLineNumber}
     *                   method should return
     * @param expected   the expected formatted string
     */
    @ParameterizedTest(name = "[{index}] lineNumber={0} → expected=\"{1}\"")
    @MethodSource("provideLineNumbers")
    void atLine_formatsCorrectly(int lineNumber, String expected) {
        // GIVEN: the static method Action.getLineNumber returns the supplied lineNumber
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockIntercon)).thenReturn(lineNumber);
            // WHEN: invoking the protected atLine method
            String result = testAction.atLine(mockIntercon);
            // THEN: the result must match the expected formatted string
            assertEquals(expected, result);
        }
    }

    @Test
    void atLine_propagates_NullPointerException_whenContextIsNull() {
        // GIVEN: static getLineNumber throws NPE when called with null
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(null)).thenThrow(new NullPointerException("intercon is null"));
            // WHEN / THEN: atLine should throw the same NPE
            NullPointerException npe = assertThrows(NullPointerException.class, () -> testAction.atLine(null), "Expected atLine(null) to throw NullPointerException");
            assertEquals("intercon is null", npe.getMessage());
        }
    }

    @Test
    void atLine_propagates_NullPointerException_whenLocatorIsNull() {
        // GIVEN: a mock context whose internal locator is null – we simulate this by
        // making the static method throw NPE for this specific mock instance.
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockIntercon)).thenThrow(new NullPointerException("locator is null"));
            // WHEN / THEN: the NPE should bubble up unchanged.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> testAction.atLine(mockIntercon), "Expected atLine(mockIntercon) to throw NullPointerException due to null locator");
            assertEquals("locator is null", npe.getMessage());
        }
    }

    @Test
    void atLine_propagates_IllegalStateException_fromGetLineNumber() {
        // GIVEN: the static method throws an IllegalStateException for the mock context
        try (MockedStatic<Action> mockedStatic = mockStatic(Action.class)) {
            mockedStatic.when(() -> Action.getLineNumber(mockIntercon)).thenThrow(new IllegalStateException("parser not positioned"));
            // WHEN / THEN: the IllegalStateException must propagate.
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> testAction.atLine(mockIntercon), "Expected atLine to propagate IllegalStateException");
            assertEquals("parser not positioned", ise.getMessage());
        }
    }
}
