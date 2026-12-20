package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EndEvent_toString_2_Test {

    private static final String EVENT_NAME = "myEndEvent";

    @Mock
    private Location // injected by MockitoExtension
    mockLocation;

    private EndEvent endEvent;

    @Nested
    @DisplayName("Exceptional scenarios")
    class ExceptionalScenarios {

        @Test
        @DisplayName("toString() throws NullPointerException when Location is null")
        void toString_throwsNPE_whenLocationIsNull() {
            // Arrange – create an EndEvent with a valid name but a null location.
            EndEvent endEvent = new EndEvent("any", null);
            // Act & Assert – the method dereferences `location`, so a NPE is expected.
            assertThrows(NullPointerException.class, endEvent::toString, "Location object is null – the method dereferences `location` and should throw NPE.");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mock behaviour for each test.
        when(mockLocation.getLineNumber()).thenReturn(42);
        when(mockLocation.getColumnNumber()).thenReturn(7);
        // Create the object under test using the mocked Location.
        endEvent = new EndEvent(EVENT_NAME, mockLocation);
        // Default stubbing – each test will override as required.
        when(mockLocation.getLineNumber()).thenReturn(0);
        when(mockLocation.getColumnNumber()).thenReturn(0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockLocation);
        reset(mockLocation);
    }

    /**
     * Supplies all normal test cases extracted from the JSON description.
     *
     * <p>Each {@code Arguments} entry contains:
     * <ul>
     *   <li>name (String, may be {@code null})</li>
     *   <li>lineNumber (Integer)</li>
     *   <li>columnNumber (Integer)</li>
     *   <li>expected formatted string</li>
     *   <li>human readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideToStringCases() {
        return Stream.of(// Standard case
        Arguments.of("event1", 10, 20, "EndEvent(event1)  [10,20]", "Standard case with a non‑empty name and positive line/column numbers."), // Empty name and zero numbers
        Arguments.of("", 0, 0, "EndEvent()  [0,0]", "Empty name string and zero line/column numbers – verifies handling of empty values."), // Null name
        Arguments.of(null, 5, 15, "EndEvent(null)  [5,15]", "Name is null – checks that `String` concatenation prints the literal \"null\"."), // Maximum int values
        Arguments.of("eventMax", Integer.MAX_VALUE, Integer.MAX_VALUE, "EndEvent(eventMax)  [2147483647,2147483647]", "Maximum int values for line/column to ensure no overflow or formatting issues."), // Negative numbers
        Arguments.of("eventNeg", -1, -5, "EndEvent(eventNeg)  [-1,-5]", "Negative line/column numbers – verifies that negative values are displayed correctly."), // Whitespace preservation
        Arguments.of("  leading and trailing  ", 1, 2, "EndEvent(  leading and trailing  )  [1,2]", "Name contains leading and trailing whitespace; verifies that whitespace is preserved in the output."), // Newline character inside name
        Arguments.of("event\nNewLine", 3, 4, "EndEvent(event\nNewLine)  [3,4]", "Name includes a newline character; checks that special characters are correctly embedded in the string representation."), // Unicode characters
        Arguments.of("イベント", 5, 6, "EndEvent(イベント)  [5,6]", "Name contains Unicode (Japanese) characters; ensures Unicode handling works as expected."), // Very long name (200 'a')
        Arguments.of("a".repeat(200), 7, 8, "EndEvent(" + "a".repeat(200) + ")  [7,8]", "Very long name (200 'a' characters) to verify that the method correctly concatenates long strings without truncation."), // Integer.MIN_VALUE for both line and column
        Arguments.of("minVals", Integer.MIN_VALUE, Integer.MIN_VALUE, "EndEvent(minVals)  [-2147483648,-2147483648]", "Both line and column numbers are set to Integer.MIN_VALUE; tests handling of the lowest possible int values."), // Mixed extreme boundaries
        Arguments.of("mixed", Integer.MIN_VALUE, Integer.MAX_VALUE, "EndEvent(mixed)  [-2147483648,2147483647]", "Combination of Integer.MIN_VALUE for line number and Integer.MAX_VALUE for column; checks mixed extreme boundaries."), // Zero line, negative column
        Arguments.of("zeroNeg", 0, -1, "EndEvent(zeroNeg)  [0,-1]", "Zero line number with a negative column number; confirms correct formatting when signs differ."));
    }

    @Test
    void toString_returnsFormattedString() {
        // given – the set‑up in @BeforeEach already defines the name and location
        // when
        String result = endEvent.toString();
        // then
        String expected = "EndEvent(" + EVENT_NAME + ")  [" + mockLocation.getLineNumber() + "," + mockLocation.getColumnNumber() + "]";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToStringCases")
    @DisplayName("EndEvent.toString() produces the expected formatted string")
    void toString_formatsCorrectly(String name, Integer lineNumber, Integer columnNumber, String expected, String description) {
        // -----------------------------------------------------------------
        // Arrange – configure the mock Location according to the test data
        // -----------------------------------------------------------------
        when(mockLocation.getLineNumber()).thenReturn(lineNumber);
        when(mockLocation.getColumnNumber()).thenReturn(columnNumber);
        // Create the EndEvent instance with the supplied name and the mocked
        // Location.  The constructor signature is assumed to be
        // EndEvent(String name, Location location) based on the existing test.
        EndEvent endEvent = new EndEvent(name, mockLocation);
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        String actual = endEvent.toString();
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expected, actual, description);
    }
}
