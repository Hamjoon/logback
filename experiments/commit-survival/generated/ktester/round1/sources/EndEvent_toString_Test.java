package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EndEvent_toString_Test {

    private static final String NAMESPACE_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "local";

    private static final String QNAME = "myElement";

    @Mock
    private Locator locatorMock;

    private EndEvent endEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Locator to return deterministic line/column numbers.
        when(locatorMock.getLineNumber()).thenReturn(10);
        when(locatorMock.getColumnNumber()).thenReturn(20);
        // Create the EndEvent instance under test.
        endEvent = new EndEvent(NAMESPACE_URI, LOCAL_NAME, QNAME, locatorMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        clearInvocations(locatorMock);
    }

    private static Stream<Arguments> standardCasesProvider() {
        return Stream.of(// Typical case
        Arguments.of("testElement", 10, 20, "  EndEvent(testElement)  [10,20]"), // Empty QName, minimal positive line/column
        Arguments.of("", 1, 1, "  EndEvent()  [1,1]"), // Null QName – String concatenation prints the literal "null"
        Arguments.of(null, 5, 5, "  EndEvent(null)  [5,5]"), // Zero line/column numbers
        Arguments.of("elem", 0, 0, "  EndEvent(elem)  [0,0]"));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("elem-1_2.3", 15, 30, "  EndEvent(elem-1_2.3)  [15,30]"), Arguments.of("測試", 2, 3, "  EndEvent(測試)  [2,3]"), Arguments.of("  ", 7, 8, "  EndEvent(  )  [7,8]"));
    }

    private static Stream<Arguments> boundaryNumbersProvider() {
        return Stream.of(// Negative numbers
        Arguments.of("test", -1, -5, "  EndEvent(test)  [-1,-5]"), // Integer.MAX_VALUE
        Arguments.of("max", Integer.MAX_VALUE, Integer.MAX_VALUE, "  EndEvent(max)  [" + Integer.MAX_VALUE + "," + Integer.MAX_VALUE + "]"), // Large but not max values with empty QName
        Arguments.of("", 9999, 8888, "  EndEvent()  [9999,8888]"));
    }

    @Test
    void toString_ShouldReturnFormattedStringContainingQNameAndLocatorInfo() {
        // given – the EndEvent instance is already prepared in @BeforeEach
        // when
        String result = endEvent.toString();
        // then
        String expected = "  EndEvent(" + QNAME + ")  [10,20]";
        assertEquals(expected, result, "toString() should format the event as \"  EndEvent(qName)  [line,column]\"");
    }

    @ParameterizedTest(name = "[{index}] qName=''{0}'', line={1}, column={2}")
    @MethodSource("standardCasesProvider")
    void toString_StandardCases(String qName, int line, int column, String expected) {
        // arrange
        when(locatorMock.getLineNumber()).thenReturn(line);
        when(locatorMock.getColumnNumber()).thenReturn(column);
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
        // act
        String result = event.toString();
        // assert
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] qName=''{0}'' with line={1}, column={2}")
    @MethodSource("specialCharactersProvider")
    void toString_SpecialCharacters(String qName, int line, int column, String expected) {
        when(locatorMock.getLineNumber()).thenReturn(line);
        when(locatorMock.getColumnNumber()).thenReturn(column);
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
        assertEquals(expected, event.toString());
    }

    @ParameterizedTest(name = "[{index}] qName=''{0}'' line={1}, column={2}")
    @MethodSource("boundaryNumbersProvider")
    void toString_BoundaryNumbers(String qName, int line, int column, String expected) {
        when(locatorMock.getLineNumber()).thenReturn(line);
        when(locatorMock.getColumnNumber()).thenReturn(column);
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, qName, locatorMock);
        assertEquals(expected, event.toString());
    }

    @Test
    void toString_NullLocator_ShouldThrow_NullPointerException() {
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", null);
        assertThrows(NullPointerException.class, event::toString, "When locator is null, toString() must throw NPE because it dereferences locator");
    }

    @Test
    void toString_GetQNameThrowsIllegalStateException_ShouldPropagate() {
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock) {

            @Override
            public String getQName() {
                throw new IllegalStateException("forced");
            }
        };
        when(locatorMock.getLineNumber()).thenReturn(1);
        when(locatorMock.getColumnNumber()).thenReturn(1);
        assertThrows(IllegalStateException.class, event::toString);
    }

    @Test
    void toString_GetQNameThrowsNullPointerException_ShouldPropagate() {
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock) {

            @Override
            public String getQName() {
                throw new NullPointerException("forced");
            }
        };
        when(locatorMock.getLineNumber()).thenReturn(1);
        when(locatorMock.getColumnNumber()).thenReturn(1);
        assertThrows(NullPointerException.class, event::toString);
    }

    @Test
    void toString_LocatorGetLineNumberThrowsIllegalStateException_ShouldPropagate() {
        when(locatorMock.getLineNumber()).thenThrow(new IllegalStateException("line error"));
        when(locatorMock.getColumnNumber()).thenReturn(1);
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
        assertThrows(IllegalStateException.class, event::toString);
    }

    @Test
    void toString_LocatorGetLineNumberThrowsRuntimeException_ShouldPropagate() {
        when(locatorMock.getLineNumber()).thenThrow(new RuntimeException("runtime line"));
        when(locatorMock.getColumnNumber()).thenReturn(1);
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
        assertThrows(RuntimeException.class, event::toString);
    }

    @Test
    void toString_LocatorGetColumnNumberThrowsIllegalStateException_ShouldPropagate() {
        when(locatorMock.getLineNumber()).thenReturn(1);
        when(locatorMock.getColumnNumber()).thenThrow(new IllegalStateException("col error"));
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
        assertThrows(IllegalStateException.class, event::toString);
    }

    @Test
    void toString_LocatorGetColumnNumberThrowsRuntimeException_ShouldPropagate() {
        when(locatorMock.getLineNumber()).thenReturn(1);
        when(locatorMock.getColumnNumber()).thenThrow(new RuntimeException("runtime col"));
        EndEvent event = new EndEvent(NAMESPACE_URI, LOCAL_NAME, "any", locatorMock);
        assertThrows(RuntimeException.class, event::toString);
    }
}
