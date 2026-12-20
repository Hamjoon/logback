package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EndEvent_toString_2_Test {

    private static final String EVENT_NAME = "testEvent";

    @Mock
    private Location // injected by MockitoExtension
    mockLocation;

    private EndEvent endEvent;

    private static final String DEFAULT_EVENT_NAME = "testEvent";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled automatically by @ExtendWith(MockitoExtension.class))
        // Configure mock behavior for line/column numbers.
        when(mockLocation.getLineNumber()).thenReturn(10);
        when(mockLocation.getColumnNumber()).thenReturn(20);
        // Create the EndEvent instance under test.
        endEvent = new EndEvent(EVENT_NAME, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        endEvent = null;
        // Mockito will reset the @Mock fields automatically.
    }

    private static Stream<Arguments> provideNormalScenarios() {
        return Stream.of(arguments("event1", 10, 20, "EndEvent(event1)  [10,20]"), arguments("", 0, 0, "EndEvent()  [0,0]"), arguments("E@#%", 123, 456, "EndEvent(E@#%)  [123,456]"));
    }

    private static Stream<Arguments> provideWhitespaceScenarios() {
        return Stream.of(arguments("  ", 12, 34, "EndEvent(  )  [12,34]"), arguments("line\nbreak", 7, 8, "EndEvent(line\nbreak)  [7,8]"));
    }

    private static Stream<Arguments> provideBoundaryScenarios() {
        return Stream.of(arguments("maxInt", Integer.MAX_VALUE, Integer.MAX_VALUE, "EndEvent(maxInt)  [" + Integer.MAX_VALUE + "," + Integer.MAX_VALUE + "]"), arguments("minInt", Integer.MIN_VALUE, Integer.MIN_VALUE, "EndEvent(minInt)  [" + Integer.MIN_VALUE + "," + Integer.MIN_VALUE + "]"), arguments("negative", -1, -5, "EndEvent(negative)  [-1,-5]"));
    }

    private static Stream<Arguments> provideNullNameScenarios() {
        return Stream.of(arguments(5, 6, "EndEvent(null)  [5,6]"));
    }

    @Test
    void toString_ShouldReturnFormattedStringContainingNameAndLocation() {
        // given – already prepared in @BeforeEach
        // when
        String result = endEvent.toString();
        // then
        String expected = "EndEvent(testEvent)  [10,20]";
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Normal scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[Normal] name=''{0}'', line={1}, col={2}")
    @MethodSource("provideNormalScenarios")
    void toString_NormalScenarios(String name, int line, int column, String expected) {
        // Arrange – configure mock location for this case
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        // Act – create EndEvent with the supplied name and invoke toString()
        endEvent = new EndEvent(name, mockLocation);
        String result = endEvent.toString();
        // Assert
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Whitespace and control characters in name
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[Whitespace] name=''{0}'', line={1}, col={2}")
    @MethodSource("provideWhitespaceScenarios")
    void toString_WhitespaceScenarios(String name, int line, int column, String expected) {
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        endEvent = new EndEvent(name, mockLocation);
        String result = endEvent.toString();
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Boundary numeric values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[Boundary] name=''{0}'', line={1}, col={2}")
    @MethodSource("provideBoundaryScenarios")
    void toString_BoundaryScenarios(String name, int line, int column, String expected) {
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        endEvent = new EndEvent(name, mockLocation);
        String result = endEvent.toString();
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Null handling – name is null (location is valid)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[NullName] line={1}, col={2}")
    @MethodSource("provideNullNameScenarios")
    void toString_NullName(int line, int column, String expected) {
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        // name == null
        endEvent = new EndEvent(null, mockLocation);
        String result = endEvent.toString();
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Null handling – location is null (should throw NPE)
     * ------------------------------------------------------------- */
    @Test
    void toString_NullLocation_ShouldThrowNullPointerException() {
        // Arrange – location is deliberately set to null
        EndEvent eventWithNullLocation = new EndEvent("eventNullLoc", null);
        // Act & Assert
        assertThrows(NullPointerException.class, eventWithNullLocation::toString, "Expected toString() to throw NullPointerException when location is null");
    }
}
