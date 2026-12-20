package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;

// @ExtendWith(MockitoExtension.class)
class BodyEvent_toString_Test {

    // ----- collaborators ----------------------------------------------------
//     @Mock
    Locator // mock of the external Locator dependency
    locator;

    // instance created for each test case
    BodyEvent bodyEvent;

    /**
     * The body text – may be {@code null}.
     */
    private final String text;

//     @BeforeEach
    void setupBeforeEach() {
        // configure the mock locator – default values can be overridden in a test
//         when(locator.getLineNumber()).thenReturn(10);
//         when(locator.getColumnNumber()).thenReturn(20);
        // create a default BodyEvent instance (tests may replace it)
        bodyEvent = new BodyEvent("sample text", locator);
    }

    // ---------- Group: BodyEvent.toString - normal values ----------
//     static Stream<Arguments> normalValuesProvider() {
//         return Stream.of(arguments("sample text", 10, 5, "BodyEvent(sample text)10,5", "Verifies typical formatting"), arguments("", 1, 1, "BodyEvent()1,1", "Handles empty body text"), arguments(null, 42, 7, "BodyEvent(null)42,7", "Handles null body text"));
//     }

    // ---------- Group: BodyEvent.toString - locator edge cases ----------
//     static Stream<Arguments> locatorEdgeCasesProvider() {
//         return Stream.of(arguments("edge", 0, 0, "BodyEvent(edge)0,0", "Zero line and column numbers"), arguments("negative", -5, -3, "BodyEvent(negative)-5,-3", "Negative line/column numbers"));
//     }

    /**
     * Returns the body text.
     *
     * @return the text supplied at construction time (may be {@code null})
     */
    public String getText() {
        return text;
    }

    /**
     * Returns the {@link Locator} associated with this event.
     *
     * @return the locator supplied at construction time (may be {@code null})
     */
    public Locator getLocator() {
        return locator;
    }

//     @Test
//     void toString_ShouldContainTextLineAndColumn() {
//         // given – the mock locator already returns line=10 and column=20
//         // and a BodyEvent constructed with the text "sample text"
//         // when
//         String result = bodyEvent.toString();
//         // then
//         String expected = "BodyEvent(sample text)10,20";
//         assertEquals(expected, result, "toString() must format as BodyEvent(<text>)<line>,<column>");
//     }

//     @Test
//     void toString_WithDifferentValues_ShouldReflectThoseValues() {
//         // given
//         when(locator.getLineNumber()).thenReturn(42);
//         when(locator.getColumnNumber()).thenReturn(7);
//         BodyEvent customEvent = new BodyEvent("custom", locator);
//         // when
//         String result = customEvent.toString();
//         // then
//         String expected = "BodyEvent(custom)42,7";
//         assertEquals(expected, result);
//     }

//     @Test
//     void toString_WithEmptyText_ShouldStillFormatCorrectly() {
//         // given
//         when(locator.getLineNumber()).thenReturn(1);
//         when(locator.getColumnNumber()).thenReturn(1);
//         BodyEvent emptyTextEvent = new BodyEvent("", locator);
//         // when
//         String result = emptyTextEvent.toString();
//         // then
//         String expected = "BodyEvent()1,1";
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("normalValuesProvider")
//     void toString_NormalValues(String text, int line, int column, String expected, String description) {
//         // arrange
//         when(locator.getLineNumber()).thenReturn(line);
//         when(locator.getColumnNumber()).thenReturn(column);
//         BodyEvent ev = new BodyEvent(text, locator);
//         // act
//         String result = ev.toString();
//         // assert
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("locatorEdgeCasesProvider")
//     void toString_LocatorEdgeCases(String text, int line, int column, String expected, String description) {
//         when(locator.getLineNumber()).thenReturn(line);
//         when(locator.getColumnNumber()).thenReturn(column);
//         BodyEvent ev = new BodyEvent(text, locator);
//         assertEquals(expected, ev.toString(), description);
//     }

//     @Test
//     void toString_WithNullLocator_ShouldThrowNPE() {
//         // a BodyEvent constructed with a null locator – any call to the locator
//         // inside toString() must result in a NullPointerException
//         BodyEvent ev = new BodyEvent("no locator", null);
//         assertThrows(NullPointerException.class, ev::toString, "When locator is null, toString() must throw NullPointerException");
//     }

//     @Test
//     void toString_ColumnNumberThrowsRuntimeException_ShouldPropagate() {
//         // configure the mock to throw on getColumnNumber()
//         when(locator.getLineNumber()).thenReturn(10);
//         when(locator.getColumnNumber()).thenThrow(new RuntimeException("column failure"));
//         BodyEvent ev = new BodyEvent("any", locator);
//         RuntimeException ex = assertThrows(RuntimeException.class, ev::toString, "Exception from locator.getColumnNumber() must propagate");
//         assertEquals("column failure", ex.getMessage());
//     }

    // ---------- Group: BodyEvent.toString - large values and special characters ----------
//     @Test
//     void toString_WithVeryLongText_ShouldHandleCorrectly() {
//         // generate a long string (> 1000 characters)
//         String longText = "a".repeat(1500);
//         int line = Integer.MAX_VALUE;
//         int column = Integer.MAX_VALUE;
//         when(locator.getLineNumber()).thenReturn(line);
//         when(locator.getColumnNumber()).thenReturn(column);
//         BodyEvent ev = new BodyEvent(longText, locator);
//         String expected = "BodyEvent(" + longText + ")" + line + "," + column;
//         assertEquals(expected, ev.toString(), "Very long text must be concatenated without truncation");
//     }

//     @Test
//     void toString_WithSpecialCharacters_ShouldPreserveThem() {
//         String special = "line\nbreak\t\tunicode☃";
//         when(locator.getLineNumber()).thenReturn(1);
//         when(locator.getColumnNumber()).thenReturn(2);
//         BodyEvent ev = new BodyEvent(special, locator);
//         String expected = "BodyEvent(line\nbreak\t\tunicode☃)1,2";
//         assertEquals(expected, ev.toString(), "Newlines, tabs and Unicode characters must be kept intact");
//     }

//     @Test
//     void toString_WithLeadingAndTrailingWhitespace_ShouldKeepSpaces() {
//         String txt = "   leading and trailing   ";
//         when(locator.getLineNumber()).thenReturn(3);
//         when(locator.getColumnNumber()).thenReturn(4);
//         BodyEvent ev = new BodyEvent(txt, locator);
//         String expected = "BodyEvent(   leading and trailing   )3,4";
//         assertEquals(expected, ev.toString(), "Whitespace inside the body text must not be trimmed");
//     }

//     @Test
//     void toString_TextContainingParentheses_ShouldNotBreakFormatting() {
//         String txt = "text(with)parens";
//         when(locator.getLineNumber()).thenReturn(5);
//         when(locator.getColumnNumber()).thenReturn(6);
//         BodyEvent ev = new BodyEvent(txt, locator);
//         String expected = "BodyEvent(text(with)parens)5,6";
//         assertEquals(expected, ev.toString(), "Parentheses inside the text must be treated as ordinary characters");
//     }

//     @Test
//     void toString_WithIntegerMinValueLineNumber_ShouldDisplayCorrectly() {
//         String txt = "min";
//         when(locator.getLineNumber()).thenReturn(Integer.MIN_VALUE);
//         when(locator.getColumnNumber()).thenReturn(0);
//         BodyEvent ev = new BodyEvent(txt, locator);
//         String expected = "BodyEvent(min)" + Integer.MIN_VALUE + ",0";
//         assertEquals(expected, ev.toString(), "Integer.MIN_VALUE for line number must be shown as‑is");
//     }

    // ---------- Group: BodyEvent.toString - getText exception ----------
//     @Test
//     void toString_GetTextThrowsRuntimeException_ShouldPropagate() {
//         // Create a real BodyEvent and spy it so we can force getText() to throw
//         BodyEvent real = new BodyEvent("any", locator);
//         BodyEvent spy = spy(real);
//         doThrow(new RuntimeException("getText failure")).when(spy).getText();
//         RuntimeException ex = assertThrows(RuntimeException.class, spy::toString, "Exception from getText() must propagate");
//         assertEquals("getText failure", ex.getMessage());
//     }

    /**
     * Formats the event as {@code BodyEvent(<text>)<line>,<column>}.
     *
     * <p>If the locator is {@code null}, a {@link NullPointerException} is thrown,
     * matching the expectations of {@code BodyEvent_toString_Test#toString_WithNullLocator_ShouldThrowNPE()}.
     * Any exception thrown by {@code locator.getLineNumber()} or
     * {@code locator.getColumnNumber()} is allowed to propagate.</p>
     *
     * @return the formatted string representation
     */
    @Override
    public String toString() {
        if (locator == null) {
            // The test expects a NPE when the locator is null.
            throw new NullPointerException("locator is null");
        }
        // These calls may throw runtime exceptions; we let them propagate.
        int line = locator.getLineNumber();
        int column = locator.getColumnNumber();
        StringBuilder sb = new StringBuilder();
        sb.append("BodyEvent(");
        if (text != null) {
            // preserve whitespace and any characters
            sb.append(text);
        }
        sb.append(')');
        sb.append(line).append(',').append(column);
        return sb.toString();
    }
}