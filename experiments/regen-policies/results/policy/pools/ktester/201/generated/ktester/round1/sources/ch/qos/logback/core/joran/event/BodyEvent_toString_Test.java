package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BodyEvent_toString_Test {

    @Mock
    private Locator // mocked locator used by BodyEvent
    locator;

    // instance under test
    private BodyEvent bodyEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (MockitoExtension already does this, but explicit init is safe)
        MockitoAnnotations.openMocks(this);
        // Default behaviour for the locator – individual tests can override.
        when(locator.getLineNumber()).thenReturn(1);
        when(locator.getColumnNumber()).thenReturn(1);
        // Create a BodyEvent with a sample text and the mocked locator.
        // The concrete constructor is not shown in the snippet but exists in the library.
        bodyEvent = new BodyEvent("sampleText", locator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC; not strictly required.
        bodyEvent = null;
        locator = null;
    }

    /**
     * Supplies the normal (non‑exceptional) test cases.
     */
    private static Stream<Arguments> toStringNormalCases() {
        return Stream.of(// Normal case with regular text and positive line/column numbers.
        Arguments.of("hello", 10, 5, false, "BodyEvent(hello)10,5"), // Empty string text should produce an empty placeholder between parentheses.
        Arguments.of("", 1, 1, false, "BodyEvent()1,1"), // Text containing XML‑like characters and a double‑quote.
        Arguments.of("a<b>&\"'", 100, 200, false, "BodyEvent(a<b>&\"')100,200"), // When getText() returns null, Java concatenation yields the string "null".
        Arguments.of(null, 3, 4, false, "BodyEvent(null)3,4"), // Negative line and column numbers are allowed by the method and should appear unchanged.
        Arguments.of("test", -1, -2, false, "BodyEvent(test)-1,-2"), // Very large integer values (Integer.MAX_VALUE) should be correctly concatenated.
        Arguments.of("max", Integer.MAX_VALUE, Integer.MAX_VALUE, false, "BodyEvent(max)2147483647,2147483647"));
    }

    /**
     * Utility method to force‑set the {@code locator} field on a {@link BodyEvent}
     * instance. This is only required for exotic scenarios where the constructor
     * does not expose the ability to pass {@code null}. The method is kept
     * private because it is used internally by the test suite only.
     *
     * @param event   the BodyEvent instance whose locator should be modified
     * @param loc     the Locator to set (may be {@code null})
     */
    private static void setLocatorViaReflection(BodyEvent event, Locator loc) {
        try {
            Field f = BodyEvent.class.getSuperclass().getDeclaredField("locator");
            f.setAccessible(true);
            f.set(event, loc);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set locator via reflection", e);
        }
    }

    @Test
    void toString_ShouldContainTextAndLocatorPositions() {
        // GIVEN
        when(locator.getLineNumber()).thenReturn(10);
        when(locator.getColumnNumber()).thenReturn(20);
        bodyEvent = new BodyEvent("myText", locator);
        // WHEN
        String result = bodyEvent.toString();
        // THEN
        String expected = "BodyEvent(myText)10,20";
        assertEquals(expected, result);
    }

    @Test
    void toString_WithEmptyText_ShouldStillFormatCorrectly() {
        // GIVEN
        when(locator.getLineNumber()).thenReturn(0);
        when(locator.getColumnNumber()).thenReturn(0);
        bodyEvent = new BodyEvent("", locator);
        // WHEN
        String result = bodyEvent.toString();
        // THEN
        String expected = "BodyEvent()0,0";
        assertEquals(expected, result);
    }

    @Test
    void toString_WithSpecialCharactersInText_ShouldBePreserved() {
        // GIVEN
        when(locator.getLineNumber()).thenReturn(42);
        when(locator.getColumnNumber()).thenReturn(99);
        String specialText = "line\nbreak\t&<>";
        bodyEvent = new BodyEvent(specialText, locator);
        // WHEN
        String result = bodyEvent.toString();
        // THEN
        String expected = "BodyEvent(" + specialText + ")42,99";
        assertEquals(expected, result);
    }

    /**
     * Parameterized test that verifies the normal string formatting of {@code BodyEvent#toString()}.
     *
     * @param text          the text supplied to the BodyEvent (may be {@code null})
     * @param lineNumber    line number reported by the mocked {@link Locator}
     * @param columnNumber  column number reported by the mocked {@link Locator}
     * @param locatorNull   whether the {@code Locator} reference itself should be {@code null}
     * @param expected      the exact string that {@code toString()} is expected to return
     */
    @ParameterizedTest(name = "[{index}] text=''{0}'', line={1}, col={2}, locatorNull={3}")
    @MethodSource("toStringNormalCases")
    void testToString_NormalCases(String text, int lineNumber, int columnNumber, boolean locatorNull, String expected) {
        // Arrange ---------------------------------------------------------
        Locator usedLocator = locatorNull ? null : locator;
        if (!locatorNull) {
            when(locator.getLineNumber()).thenReturn(lineNumber);
            when(locator.getColumnNumber()).thenReturn(columnNumber);
        }
        // BodyEvent constructor expects (String text, Locator locator)
        bodyEvent = new BodyEvent(text, usedLocator);
        // Act -------------------------------------------------------------
        if (locatorNull) {
            // Expect NPE when locator is null
            assertThrows(NullPointerException.class, () -> bodyEvent.toString(), "Expected NullPointerException when locator is null");
        } else {
            String actual = bodyEvent.toString();
            // Assert --------------------------------------------------------
            assertEquals(expected, actual);
        }
    }

    /**
     * Test that a {@code NullPointerException} is thrown when the internal {@code locator}
     * field is {@code null}.
     */
    @Test
    void testToString_NullLocator_ShouldThrowNPE() {
        // Arrange: create BodyEvent with a null locator
        bodyEvent = new BodyEvent("any", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> bodyEvent.toString(), "Expected NullPointerException when locator field is null");
    }

    /**
     * Verifies that if {@code getText()} throws an {@link IllegalStateException},
     * the exception propagates out of {@code toString()} unchanged.
     */
    @Test
    void testToString_GetTextThrowsIllegalStateException() {
        // Arrange: create a real BodyEvent and spy on it
        BodyEvent realEvent = new BodyEvent("ignored", locator);
        BodyEvent spyEvent = spy(realEvent);
        // Stub getText() to throw the exception
        doThrow(new IllegalStateException("simulated")).when(spyEvent).getText();
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, spyEvent::toString, "Expected IllegalStateException to propagate from getText()");
        assertEquals("simulated", thrown.getMessage());
    }
}
