package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class BodyEvent_toString_2_Test {

    /**
     * Mocked {@link Location} used by the {@link BodyEvent} instance.
     */
    private Location location;

    /**
     * Instance of the class under test.
     */
    private BodyEvent bodyEvent;

    //     @Mock
    private Location locationMock;

    @BeforeEach
    void setUp() {
        // No explicit initialisation needed – Mockito creates the mock.
        bodyEvent = null;
    }

    @AfterEach
    void tearDown() {
        bodyEvent = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a mock Location and stub its line/column numbers for the
        // non‑parameterised tests.
        location = mock(Location.class);
        when(location.getLineNumber()).thenReturn(42);
        when(location.getColumnNumber()).thenReturn(7);
        // Create a BodyEvent with a sample text – this instance is only used in
        // the simple test that checks handling of empty text.
        bodyEvent = new BodyEvent("sample-text", location);
    }

    //     @AfterEach
    void teardownAfterEach() {
        bodyEvent = null;
        location = null;
    }

    /**
     * Scenarios that are expected to succeed.
     */
//     private static Stream<TestData> successCases() {
//         return Stream.of(// Normal behaviour
//         new TestData("Hello World", 10, 20, null, "BodyEvent(Hello World)10,20"), // Null text handling – the string literal "null" is produced by concatenation
//         new TestData(null, 5, 15, null, "BodyEvent(null)5,15"), // Empty text handling
//         new TestData("", 30, 40, null, "BodyEvent()30,40"), // New‑line is kept as \n in the string representation
//         new TestData("Line1\nLine2", 12, 34, null, "BodyEvent(Line1\nLine2)12,34"), // Unicode symbols
//         new TestData("©✓✔", 7, 8, null, "BodyEvent(©✓✔)7,8"), // Zero line/column numbers
//         new TestData("ZeroTest", 0, 0, null, "BodyEvent(ZeroTest)0,0"), // Negative line/column numbers (note the space before the minus sign comes from the original concat)
//         new TestData("Negative", -5, -10, null, "BodyEvent(Negative) -5,-10"), // Maximum integer values
//         new TestData("MaxInt", Integer.MAX_VALUE, Integer.MAX_VALUE, null, "BodyEvent(MaxInt)2147483647,2147483647"));
//     }

    /**
     * Scenarios that are expected to throw an exception.
     */
//     private static Stream<TestData> exceptionCases() {
//         return Stream.of(// Null location handling – NPE when accessing location.getLineNumber()
//         new TestData("any", null, null, NullPointerException.class, null), // Both null text and null location – NPE still from location
//         new TestData(null, null, null, NullPointerException.class, null), // Location throws a RuntimeException on getLineNumber()
//         new TestData("Crash", null, null, RuntimeException.class, null), // getText() throws a RuntimeException (handled via spy)
//         new TestData("ignored", null, null, RuntimeException.class, null));
//     }

//     @ParameterizedTest(name = "[{index}] toString() → {4}")
//     @MethodSource("successCases")
//     void toString_ShouldReturnFormattedString(TestData data) {
//         // Arrange -----------------------------------------------------------
//         when(locationMock.getLineNumber()).thenReturn(data.line());
//         when(locationMock.getColumnNumber()).thenReturn(data.column());
//         bodyEvent = new BodyEvent(data.text(), locationMock);
//         // Act ---------------------------------------------------------------
//         String result = bodyEvent.toString();
//         // Assert ------------------------------------------------------------
//         assertEquals(data.expectedString(), result, () -> "Unexpected toString() result for text='" + data.text() + "'");
//     }

//     @ParameterizedTest(name = "[{index}] toString() throws {3}")
//     @MethodSource("exceptionCases")
//     void toString_ShouldPropagateExceptions(TestData data) {
//         // Arrange -----------------------------------------------------------
//         if (data.expectedException() == NullPointerException.class) {
//             // Null location case – pass null as the location argument.
//             bodyEvent = new BodyEvent(data.text(), null);
//         } else if (data.expectedException() == RuntimeException.class && "Crash".equals(data.text())) {
//             // Location that throws RuntimeException on getLineNumber()
//             Location explodingLocation = mock(Location.class);
//             when(explodingLocation.getLineNumber()).thenThrow(new RuntimeException("boom"));
//             when(explodingLocation.getColumnNumber()).thenReturn(1);
//             bodyEvent = new BodyEvent(data.text(), explodingLocation);
//         } else if (data.expectedException() == RuntimeException.class && "ignored".equals(data.text())) {
//             // Spy BodyEvent where getText() throws RuntimeException
//             when(locationMock.getLineNumber()).thenReturn(1);
//             when(locationMock.getColumnNumber()).thenReturn(1);
//             BodyEvent real = new BodyEvent("valid", locationMock);
//             bodyEvent = spy(real);
//             doThrow(new RuntimeException("text failure")).when(bodyEvent).getText();
//         } else {
//             fail("Test data configuration error – unexpected exception type");
//         }
//         // Act & Assert -------------------------------------------------------
//         assertThrows(data.expectedException(), () -> bodyEvent.toString(), () -> "Expected " + data.expectedException().getSimpleName() + " to be thrown");
//     }

    @Test
    void toString_WithEmptyText_ShouldHandleGracefully() {
        // given
        when(locationMock.getLineNumber()).thenReturn(1);
        when(locationMock.getColumnNumber()).thenReturn(1);
        BodyEvent emptyTextEvent = new BodyEvent("", locationMock);
        // when
        String result = emptyTextEvent.toString();
        // then
        assertEquals("BodyEvent()1,1", result, "BodyEvent.toString() should correctly format when the text is empty");
    }
}