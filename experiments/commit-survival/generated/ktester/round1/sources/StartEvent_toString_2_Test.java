package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.Collections;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StartEvent_toString_2_Test {

    // ----- Test fixtures ----------------------------------------------------
    private StartEvent startEvent;

//     @Mock
    private Location // mocked Location used by StartEvent
    mockLocation;

    @BeforeEach
    void setupBeforeEach() {
        // Arrange: common data for each test (will be overwritten in the
        // parameterized tests where a different configuration is required).
        String elementName = "testElement";
        // Mock the Location to return deterministic line/column numbers.
//         when(mockLocation.getLineNumber()).thenReturn(10);
//         when(mockLocation.getColumnNumber()).thenReturn(20);
        // An empty iterator of attributes – the constructor expects one.
        Iterator<Attribute> emptyAttributeIterator = Collections.emptyIterator();
        // ElementPath can be a simple, empty instance.
        ElementPath elementPath = new ElementPath();
        // Create the instance under test using the package‑private constructor.
        startEvent = new StartEvent(elementPath, elementName, emptyAttributeIterator, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        startEvent = null;
    }

    /**
     * Supplies the test data for {@link #toString_returnsExpectedRepresentation}.
     */
//     private static Stream<Arguments> provideToStringCases() {
//         return Stream.of(// Normal case: non‑null name and a location with positive line/column numbers.
//         Arguments.of("event", 10, 20, "StartEvent(event)  [10,20]"), // Empty name string should appear as an empty token between the parentheses.
//         Arguments.of("", 1, 1, "StartEvent()  [1,1]"), // When the event name is null, String.valueOf(null) yields the literal "null".
//         Arguments.of(null, 5, 5, "StartEvent(null)  [5,5]"), // Zero values for line and column numbers are permitted.
//         Arguments.of("zero", 0, 0, "StartEvent(zero)  [0,0]"), // Negative line/column numbers (although unusual) are concatenated verbatim.
//         Arguments.of("neg", -1, -2, "StartEvent(neg)  [-1,-2]"));
//     }

    // ----- Tests ------------------------------------------------------------
//     @Test
//     void toString_returnsCorrectRepresentation() {
//         // Arrange
//         Location mockLocation = mock(Location.class);
//         when(mockLocation.getLineNumber()).thenReturn(10);
//         when(mockLocation.getColumnNumber()).thenReturn(20);
//         Iterator<Attribute> emptyAttributeIterator = Collections.emptyIterator();
//         ElementPath elementPath = new ElementPath();
//         StartEvent startEvent = new StartEvent(elementPath, "testElement", emptyAttributeIterator, mockLocation);
//         // Act
//         String result = startEvent.toString();
//         // Assert
//         assertEquals("StartEvent(testElement)  [10,20]", result);
//     }

    /**
     * Verifies that {@code toString()} produces the expected textual representation
     * for various combinations of element name and location line/column numbers.
     */
//     @ParameterizedTest(name = "{index}: name=''{0}'', line={1}, column={2} => ''{3}''")
//     @MethodSource("provideToStringCases")
//     void toString_returnsExpectedRepresentation(String name, int lineNumber, int columnNumber, String expected) {
//         // Arrange
//         Location loc = mock(Location.class);
//         when(loc.getLineNumber()).thenReturn(lineNumber);
//         when(loc.getColumnNumber()).thenReturn(columnNumber);
//         Iterator<Attribute> emptyIter = Collections.emptyIterator();
//         ElementPath elementPath = new ElementPath();
//         StartEvent startEvent = new StartEvent(elementPath, name, emptyIter, loc);
//         // Act
//         String result = startEvent.toString();
//         // Assert
//         assertEquals(expected, result);
//     }

    /**
     * Ensures that a {@link NullPointerException} is thrown when the underlying
     * {@link Location} reference is {@code null}.
     */
    @Test
    void toString_throwsNPE_whenLocationIsNull() {
        // Arrange
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        ElementPath elementPath = new ElementPath();
        StartEvent startEvent = new StartEvent(elementPath, "event", emptyIter, null);
        // Act & Assert
        assertThrows(NullPointerException.class, startEvent::toString, "Expected NPE when Location is null");
    }

    /**
     * Ensures that a {@link NullPointerException} is also thrown when both the
     * name and the {@link Location} are {@code null}.
     */
    @Test
    void toString_throwsNPE_whenNameAndLocationAreNull() {
        // Arrange
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        ElementPath elementPath = new ElementPath();
        StartEvent startEvent = new StartEvent(elementPath, null, emptyIter, null);
        // Act & Assert
        assertThrows(NullPointerException.class, startEvent::toString, "Expected NPE when both name and Location are null");
    }
}