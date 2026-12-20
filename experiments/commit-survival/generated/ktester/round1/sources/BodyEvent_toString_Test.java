package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BodyEvent_toString_Test {

    private static final String SAMPLE_TEXT = "hello world";

    private static final int SAMPLE_LINE = 42;

    private static final int SAMPLE_COLUMN = 7;

    @Mock
    private Locator locatorMock;

    private BodyEvent bodyEvent;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final String text;

        final int line;

        final int column;

        final String expected;

        final String description;

        ArgumentsHolder(String text, int line, int column, String expected, String description) {
            this.text = text;
            this.line = line;
            this.column = column;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default stubbing – individual tests can override as needed.
        when(locatorMock.getLineNumber()).thenReturn(SAMPLE_LINE);
        when(locatorMock.getColumnNumber()).thenReturn(SAMPLE_COLUMN);
        // Use the package‑private constructor that accepts the initial text and a Locator.
        bodyEvent = new BodyEvent(SAMPLE_TEXT, locatorMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(locatorMock);
    }

    /**
     * Parameter provider for normal, empty and null text scenarios.
     */
    private static Stream<ArgumentsHolder> toStringTextProvider() {
        return Stream.of(// Normal text
        new ArgumentsHolder("Hello World", 1, 5, "BodyEvent(Hello World)1,5", "Normal text with valid locator"), // Empty text
        new ArgumentsHolder("", 2, 10, "BodyEvent()2,10", "Empty text with valid locator"), // Null text – we pass {@code null} to the constructor; the implementation is expected
        // to treat it as the literal string "null" when concatenated.
        new ArgumentsHolder(null, 3, 15, "BodyEvent(null)3,15", "Null text with valid locator"));
    }

    @Test
    void toString_returnsExpectedFormat() {
        // given – the BodyEvent instance is already prepared in @BeforeEach
        // when
        String result = bodyEvent.toString();
        // then
        String expected = "BodyEvent(" + SAMPLE_TEXT + ")" + SAMPLE_LINE + "," + SAMPLE_COLUMN;
        assertEquals(expected, result, "toString() should concatenate class name, text, line and column numbers correctly");
    }

    @Test
    void toString_handlesEmptyText() {
        // given – stub the locator **before** creating the BodyEvent instance
        when(locatorMock.getLineNumber()).thenReturn(1);
        when(locatorMock.getColumnNumber()).thenReturn(1);
        BodyEvent emptyTextEvent = new BodyEvent("", locatorMock);
        // when
        String result = emptyTextEvent.toString();
        // then
        // Expected format: "BodyEvent()1,1"
        String expected = "BodyEvent()" + 1 + "," + 1;
        assertEquals(expected, result, "toString() should correctly handle an empty text payload");
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("toStringTextProvider")
    void toString_variousTexts(ArgumentsHolder args) {
        // given
        when(locatorMock.getLineNumber()).thenReturn(args.line);
        when(locatorMock.getColumnNumber()).thenReturn(args.column);
        BodyEvent event = new BodyEvent(args.text, locatorMock);
        // when
        String result = event.toString();
        // then
        assertEquals(args.expected, result, "toString() output does not match expected for case: " + args.description);
    }

    @Test
    void toString_nullLocator_throwsNullPointerException() {
        // given – a BodyEvent with a null locator
        // when / then
        assertThrows(NullPointerException.class, () -> new BodyEvent("any", null), "Constructing a BodyEvent with a null locator should throw NullPointerException");
    }
}
