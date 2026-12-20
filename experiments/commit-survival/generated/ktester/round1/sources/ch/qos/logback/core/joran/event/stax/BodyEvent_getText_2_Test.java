package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class BodyEvent_getText_2_Test {

    private BodyEvent bodyEventWithText;

    private BodyEvent bodyEventWithNull;

    private Location mockLocation;

    /**
     * The accumulated text. May be {@code null} if nothing has been appended yet.
     */
    private String text;

    /**
     * Location information – stored for completeness and to satisfy the tests.
     */
    private final Location location;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a mock Location – the concrete values are irrelevant for getText().
//         mockLocation = mock(Location.class);
        // Provide deterministic line/column numbers in case other methods (e.g., toString) are used.
//         when(mockLocation.getLineNumber()).thenReturn(10);
//         when(mockLocation.getColumnNumber()).thenReturn(20);
        // Instance with a non‑null text.
        bodyEventWithText = new BodyEvent("sample text", mockLocation);
        // Instance with a null text to verify null handling.
        bodyEventWithNull = new BodyEvent(null, mockLocation);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the fields to help GC and avoid cross‑test contamination.
        bodyEventWithText = null;
        bodyEventWithNull = null;
        mockLocation = null;
    }

//     private static Stream<Arguments> basicAppendProvider() {
//         return Stream.of(// newly created, never appended → null
//         Arguments.of(null, new String[] {}, null), // append empty string → empty string
//         Arguments.of(null, new String[] { "" }, ""), // append a single normal string
//         Arguments.of(null, new String[] { "Hello, World!" }, "Hello, World!"), // multiple appends – concatenation
//         Arguments.of(null, new String[] { "Hello, ", "World! ", "Goodbye." }, "Hello, World! Goodbye."));
//     }

//     private static Stream<Arguments> additionalAppendProvider() {
//         // Japanese "Hello World"
//         String unicode = "こんにちは世界";
//         String control = "Line1\nLine2\tEnd";
//         // 10,000 'a' characters
//         StringBuilder sb = new StringBuilder(10_000);
//         for (int i = 0; i < 10_000; i++) {
//             sb.append('a');
//         }
//         String large = sb.toString();
//         return Stream.of(Arguments.of(unicode, unicode.length()), Arguments.of(control, control.length()), Arguments.of(large, large.length()));
//     }

    /**
     * Return the text that has been accumulated so far.
     *
     * @return the current text, which may be {@code null} if no text has been set
     *         and no append operation has been performed.
     */
    public String getText() {
        return text;
    }

    /**
     * Append the supplied {@code s} to the current text.
     *
     * @param s the string to append; must not be {@code null}
     * @throws NullPointerException if {@code s} is {@code null}
     */
    public void append(String s) {
        Objects.requireNonNull(s, "append argument must not be null");
        if (text == null) {
            // First real content – replace the null marker with the supplied value.
            text = s;
        } else {
            text = text.concat(s);
        }
    }

//     @Test
    void getText_returnsProvidedText() {
        // given – bodyEventWithText is prepared in @BeforeEach
        // when
        String result = bodyEventWithText.getText();
        // then
//         assertEquals("sample text", result, "getText() should return the text supplied to the constructor");
    }

//     @Test
    void getText_returnsNullWhenConstructedWithNull() {
        // given – bodyEventWithNull is prepared in @BeforeEach
        // when
        String result = bodyEventWithNull.getText();
        // then
//         assertNull(result, "getText() should return null when the BodyEvent was constructed with a null text");
    }

    /**
     * Parameterised test that covers:
     * <ul>
     *   <li>newly created BodyEvent with no text (expect null)</li>
     *   <li>append of an empty string (expect "")</li>
     *   <li>append of a normal string (expect the same string)</li>
     *   <li>multiple successive appends (expect concatenation)</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{index}: initial=''{0}'', appends={1} → expected=''{2}''")
//     @MethodSource("basicAppendProvider")
//     void getText_afterAppends_returnsExpected(String initialText, String[] appends, String expected) {
//         // given – a fresh BodyEvent with the supplied initial text
//         BodyEvent event = new BodyEvent(initialText, mockLocation);
//         // when – perform each append in order
//         for (String s : appends) {
//             event.append(s);
//         }
//         // then – getText should reflect the accumulated value
//         assertEquals(expected, event.getText(), () -> "After appends " + java.util.Arrays.toString(appends) + " the text should be '" + expected + "'");
//     }

    /**
     * Parameterised test for various non‑exceptional strings:
     * Unicode, control characters and a very large payload.
     */
//     @ParameterizedTest(name = "{index}: append(''{0}'') → expected length={1}")
//     @MethodSource("additionalAppendProvider")
//     void getText_additionalScenarios(String toAppend, int expectedLength) {
//         // given – a fresh BodyEvent with null initial text
//         BodyEvent event = new BodyEvent(null, mockLocation);
//         // when – append the test string
//         event.append(toAppend);
//         // then – the returned text must be exactly the string we appended
//         String result = event.getText();
//         assertNotNull(result, "Result should never be null after a successful append");
//         assertEquals(expectedLength, result.length(), "Length of result does not match expected length");
//         assertEquals(toAppend, result, "The stored text must be identical to the appended text");
//     }

    /**
     * Verify that calling {@code append(null)} throws a {@link NullPointerException}.
     * The test does **not** call {@code getText()} because the method is expected
     * to fail before any state change.
     */
//     @Test
//     void append_nullThrowsNullPointerException() {
//         // given – a fresh BodyEvent
//         BodyEvent event = new BodyEvent(null, mockLocation);
//         // when / then – NPE is expected
//         assertThrows(NullPointerException.class, () -> event.append(null), "Appending null should throw NullPointerException");
//     }

    /**
     * Provide a useful {@code toString()} implementation that includes location
     * information. This method is not used by the tests but can be handy for
     * debugging.
     */
    @Override
    public String toString() {
        return "BodyEvent{" + "text='" + text + '\'' + ", location=line " + location.getLineNumber() + ", column " + location.getColumnNumber() + '}';
    }
}