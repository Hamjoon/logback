package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BodyEvent_toString_2_Test {

    @Mock
    private Location // mocked dependency used by BodyEvent
    mockLocation;

    // for manual mock cleanup (optional)
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing – individual tests can override if needed.
        // Marked as lenient so that tests which do not use these stubs
        // (e.g. null location) do not trigger UnnecessaryStubbingException.
        lenient().when(mockLocation.getLineNumber()).thenReturn(1);
        lenient().when(mockLocation.getColumnNumber()).thenReturn(1);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Creates a {@link BodyEvent} instance using the package‑private constructor.
     */
    private BodyEvent createEvent(String text, Location location) {
        // The constructor is package‑private; we are in the same package.
        return new BodyEvent(text, location);
    }

    /**
     * Sets the private {@code location} field of {@code event} via reflection.
     */
    private void setLocationReflectively(BodyEvent event, Location location) throws Exception {
        Field locField = StaxEvent.class.getDeclaredField("location");
        locField.setAccessible(true);
        locField.set(event, location);
    }

    private static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(Arguments.of("Hello World", 10, 20, "BodyEvent(Hello World)10,20", "Typical case: normal string, line 10, column 20"), Arguments.of("12345", 1, 1, "BodyEvent(12345)1,1", "Numeric text, start of document"), Arguments.of("Hello\nWorld", 5, 15, "BodyEvent(Hello\nWorld)5,15", "Text containing newline character"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("", 0, 0, "BodyEvent()0,0", "Empty text and zero line/column"), Arguments.of(null, 100, 200, "BodyEvent(null)100,200", "Null text with large line/column numbers"), Arguments.of("   ", -1, -1, "BodyEvent(   )-1,-1", "Whitespace text with negative line/column"), Arguments.of("特殊字符", 42, 7, "BodyEvent(特殊字符)42,7", "Unicode (Chinese) characters"));
    }

    private static Stream<Arguments> additionalStandardProvider() {
        return Stream.of(Arguments.of("abc(def)", 3, 4, "BodyEvent(abc(def))3,4", "Text contains parentheses"), Arguments.of("a,b,c", 7, 8, "BodyEvent(a,b,c)7,8", "Text contains commas"), Arguments.of("null", 5, 5, "BodyEvent(null)5,5", "Literal string \"null\" (non‑null reference)"));
    }

    private static Stream<Arguments> boundaryValueProvider() {
        // Very long text (10 000 characters) – generated dynamically.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longText = sb.toString();
        return Stream.of(Arguments.of(longText, 123, 456, "BodyEvent(" + longText + ")123,456", "Very long text (10 000 chars) with typical line/column"));
    }

    @Test
    void toString_returnsExpectedFormat_withNormalText() {
        // GIVEN
        String text = "sampleText";
        when(mockLocation.getLineNumber()).thenReturn(10);
        when(mockLocation.getColumnNumber()).thenReturn(20);
        BodyEvent event = new BodyEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        String expected = "BodyEvent(" + text + ")" + 10 + "," + 20;
        assertEquals(expected, result, "toString() should concatenate class name, text, line and column numbers");
    }

    @Test
    void toString_handlesNullTextGracefully() {
        // GIVEN
        when(mockLocation.getLineNumber()).thenReturn(5);
        when(mockLocation.getColumnNumber()).thenReturn(8);
        BodyEvent event = new BodyEvent(null, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        String expected = "BodyEvent(null)5,8";
        assertEquals(expected, result, "toString() should represent a null text as the literal string \"null\"");
    }

    @Test
    void toString_usesLocationValuesProvidedByMock() {
        // GIVEN
        String text = "xyz";
        when(mockLocation.getLineNumber()).thenReturn(123);
        when(mockLocation.getColumnNumber()).thenReturn(456);
        BodyEvent event = new BodyEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        assertTrue(result.contains(String.valueOf(123)), "Line number should appear in output");
        assertTrue(result.contains(String.valueOf(456)), "Column number should appear in output");
        assertTrue(result.startsWith("BodyEvent(" + text + ")"), "Output should start with the class name and the provided text");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("standardBehaviorProvider")
    void toString_standardBehavior(String text, Integer line, Integer column, String expected, String description) throws Exception {
        // GIVEN
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        BodyEvent event = createEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("edgeCaseProvider")
    void toString_edgeCases(String text, Integer line, Integer column, String expected, String description) throws Exception {
        // GIVEN
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        BodyEvent event = createEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("additionalStandardProvider")
    void toString_additionalStandard(String text, Integer line, Integer column, String expected, String description) throws Exception {
        // GIVEN
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        BodyEvent event = createEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("boundaryValueProvider")
    void toString_boundaryValues(String text, Integer line, Integer column, String expected, String description) throws Exception {
        // GIVEN
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        BodyEvent event = createEvent(text, mockLocation);
        // WHEN
        String result = event.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toString_nullLocation_throwsNPE() {
        // GIVEN
        // location is null
        BodyEvent event = createEvent("any", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, event::toString, "When location is null a NullPointerException should be thrown");
    }

    @Test
    void toString_getTextThrowsNPE_propagates() throws Exception {
        // GIVEN
        BodyEvent real = createEvent("initial", mockLocation);
        BodyEvent spy = spy(real);
        doThrow(new NullPointerException("getText NPE")).when(spy).getText();
        // WHEN / THEN
        assertThrows(NullPointerException.class, spy::toString, "If getText() throws NPE it should be propagated");
    }

    @Test
    void toString_locationGetLineNumberThrows_propagates() {
        // GIVEN
        when(mockLocation.getLineNumber()).thenThrow(new IllegalStateException("line NPE"));
        BodyEvent event = createEvent("text", mockLocation);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, event::toString, "Exception from location.getLineNumber() should propagate");
    }

    @Test
    void toString_locationGetColumnNumberThrows_propagates() {
        // GIVEN
        when(mockLocation.getColumnNumber()).thenThrow(new IllegalStateException("col NPE"));
        BodyEvent event = createEvent("text", mockLocation);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, event::toString, "Exception from location.getColumnNumber() should propagate");
    }
}
