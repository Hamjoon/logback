package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.Collections;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class StartEvent_toString_2_Test {

    private static final String ELEMENT_NAME = "testElement";

    private StartEvent startEvent;

    @Mock
    private Location mockLocation;

    /**
     * A reusable empty iterator for attribute lists – the toString() method does not use it.
     */
    private static final Iterator<Attribute> EMPTY_ATTRIBUTE_ITERATOR = Collections.emptyIterator();

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Location to return deterministic line/column numbers.
        when(mockLocation.getLineNumber()).thenReturn(10);
        when(mockLocation.getColumnNumber()).thenReturn(20);
        // An empty iterator of Attribute objects is sufficient for this test.
        Iterator<Attribute> emptyAttributeIterator = Collections.emptyIterator();
        // ElementPath can be a simple instance – its internal state is not used by toString().
        ElementPath elementPath = new ElementPath();
        // Create the StartEvent instance under test.
        startEvent = new StartEvent(elementPath, ELEMENT_NAME, emptyAttributeIterator, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockLocation);
        reset(mockLocation);
    }

    /**
     * Supplies all normal test cases where {@code Location} is non‑null.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>element name (may be {@code null} or empty)</li>
     *   <li>line number (Integer, may be negative, zero or extreme values)</li>
     *   <li>column number (Integer, same constraints as line)</li>
     *   <li>expected string produced by {@code StartEvent.toString()}</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideToStringCases() {
        return Stream.of(// Standard case
        Arguments.of("root", 10, 5, "StartEvent(root)  [10,5]"), // Edge case: zero line/column
        Arguments.of("node", 0, 0, "StartEvent(node)  [0,0]"), // Negative values
        Arguments.of("leaf", -1, -20, "StartEvent(leaf)  [-1,-20]"), // Null name – concatenation yields the literal "null"
        Arguments.of(null, 3, 7, "StartEvent(null)  [3,7]"), // Very long name (20 characters)
        Arguments.of("aaaaaaaaaaaaaaaaaaaa", 1, 1, "StartEvent(aaaaaaaaaaaaaaaaaaaa)  [1,1]"), // Empty name string
        Arguments.of("", 5, 10, "StartEvent()  [5,10]"), // Name containing a space
        Arguments.of("my node", 2, 3, "StartEvent(my node)  [2,3]"), // Unicode characters
        Arguments.of("根节点", 7, 8, "StartEvent(根节点)  [7,8]"), // Positive line, negative column
        Arguments.of("positiveNegative", 15, -5, "StartEvent(positiveNegative)  [15,-5]"), // Negative line, positive column
        Arguments.of("negativePositive", -12, 9, "StartEvent(negativePositive)  [-12,9]"), // Max int values
        Arguments.of("maxInt", Integer.MAX_VALUE, Integer.MAX_VALUE, "StartEvent(maxInt)  [2147483647,2147483647]"), // Min int values
        Arguments.of("minInt", Integer.MIN_VALUE, Integer.MIN_VALUE, "StartEvent(minInt)  [-2147483648,-2147483648]"), // Zero line, large column
        Arguments.of("zeroLine", 0, 12345, "StartEvent(zeroLine)  [0,12345]"), // Large line, zero column
        Arguments.of("zeroCol", 12345, 0, "StartEvent(zeroCol)  [12345,0]"));
    }

    @Test
    void toString_returnsCorrectFormat() {
        // Expected format: StartEvent(<name>)  [<line>,<column>]
        String expected = "StartEvent(" + ELEMENT_NAME + ")  [" + 10 + "," + 20 + "]";
        assertEquals(expected, startEvent.toString(), "toString() should format the event name and location correctly");
    }

    /**
     * Verifies that {@code StartEvent.toString()} returns the exact formatted string
     * for a wide range of element names and location values.
     *
     * @param name     the element name (may be {@code null} or empty)
     * @param line     the line number reported by {@link Location}
     * @param column   the column number reported by {@link Location}
     * @param expected the exact string that {@code toString()} should produce
     */
    @ParameterizedTest(name = "{index}: name=''{0}'', line={1}, column={2}")
    @MethodSource("provideToStringCases")
    void toString_formatsCorrectly(String name, int line, int column, String expected) {
        // -----------------------------------------------------------------
        // Arrange – configure the mock Location for this specific case
        // -----------------------------------------------------------------
        when(mockLocation.getLineNumber()).thenReturn(line);
        when(mockLocation.getColumnNumber()).thenReturn(column);
        // ElementPath is irrelevant for toString(); a plain instance is sufficient.
        ElementPath elementPath = new ElementPath();
        // -----------------------------------------------------------------
        // Act – create the StartEvent and invoke toString()
        // -----------------------------------------------------------------
        StartEvent event = new StartEvent(elementPath, name, EMPTY_ATTRIBUTE_ITERATOR, mockLocation);
        String actual = event.toString();
        // -----------------------------------------------------------------
        // Assert – the output must match the expected format exactly
        // -----------------------------------------------------------------
        assertEquals(expected, actual, () -> "Unexpected toString() result for name='" + name + "', line=" + line + ", column=" + column);
    }

    /**
     * When the {@code Location} reference supplied to {@link StartEvent} is {@code null},
     * the {@code toString()} implementation attempts to dereference it, which must
     * result in a {@link NullPointerException}.
     */
    @Test
    void toString_nullLocation_throwsNullPointerException() {
        // -----------------------------------------------------------------
        // Arrange – create a StartEvent with a null Location
        // -----------------------------------------------------------------
        ElementPath elementPath = new ElementPath();
        StartEvent event = new StartEvent(elementPath, "test", EMPTY_ATTRIBUTE_ITERATOR, null);
        // -----------------------------------------------------------------
        // Act & Assert – calling toString() should throw NPE
        // -----------------------------------------------------------------
        assertThrows(NullPointerException.class, event::toString, "toString() should throw NullPointerException when Location is null");
    }
}