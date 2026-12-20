package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockitoAnnotations;

@ExtendWith(MockitoExtension.class)
class BodyEvent_getText_2_Test {

    /**
     * Mocked {@link Location} required by the {@link BodyEvent} constructor.
     */
    @Mock
    private Location mockLocation;

    /**
     * Instance under test.
     */
    private BodyEvent bodyEvent;

    /**
     * The accumulated text; may be {@code null}.
     */
    private String text;

    /**
     * Information from the supplied {@link Location}. Stored only to make
     *  the stubbings in the test class relevant.
     */
    private final int lineNumber;

    private final int columnNumber;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the mocks for this test method.
        MockitoAnnotations.openMocks(this);
        // Provide sensible defaults for the location – not required for getText()
        // but useful if other methods (e.g., toString) are exercised later.
        when(mockLocation.getLineNumber()).thenReturn(1);
        when(mockLocation.getColumnNumber()).thenReturn(1);
    }

    /**
     * Returns the text accumulated so far.
     *
     * @return the current text, or {@code null} if no text has been set
     */
    public String getText() {
        return text;
    }

    /**
     * Appends the supplied string to the current text.
     *
     * <p>If {@code str} is {@code null} the method does nothing.
     * If the current text is {@code null}, it is replaced by {@code str}
     * (which may be an empty string).</p>
     *
     * @param str the string to append; may be {@code null}
     */
    public void append(String str) {
        if (str == null) {
            // No change when appending null.
            return;
        }
        if (text == null) {
            // may become an empty string
            text = str;
        } else {
            // simple concatenation
            text = text + str;
        }
    }

    // Getters for the location data (not used by the tests but useful for debugging)
    public int getLineNumber() {
        return lineNumber;
    }

    public int getColumnNumber() {
        return columnNumber;
    }

//     @Test
//     @DisplayName("getText() returns the text supplied to the constructor")
//     void getText_returnsConstructorValue() {
//         // given
//         String expected = "sample text";
//         bodyEvent = new BodyEvent(expected, mockLocation);
//         // when
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(expected, actual, "getText() should return the exact string passed to the constructor");
//     }

//     @Test
//     @DisplayName("getText() returns null when constructed with a null text")
//     void getText_returnsNullWhenConstructedWithNull() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         // when
//         String actual = bodyEvent.getText();
//         // then
//         assertNull(actual, "getText() should return null when the BodyEvent was created with a null text");
//     }

//     @Test
//     @DisplayName("initialState: getText() is null before any append")
//     void initialState_getTextReturnsNull() {
//         // given – a BodyEvent created with null text (no initial content)
//         bodyEvent = new BodyEvent(null, mockLocation);
//         // when
//         String actual = bodyEvent.getText();
//         // then
//         assertNull(actual, "When no text has been appended, getText() should return null");
//     }

//     @Test
//     @DisplayName("appendSingleNonEmptyString: getText() returns the appended string")
//     void appendSingleNonEmptyString() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         String toAppend = "Hello World";
//         // when
//         bodyEvent.append(toAppend);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(toAppend, actual, "After a single append, getText() should return exactly the appended value");
//     }

//     @Test
//     @DisplayName("appendMultipleStrings: getText() returns concatenated result")
//     void appendMultipleStrings() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         String[] parts = { "Hello ", "World! ", "Goodbye." };
//         StringBuilder expectedBuilder = new StringBuilder();
//         for (String p : parts) {
//             expectedBuilder.append(p);
//         }
//         String expected = expectedBuilder.toString();
//         // when
//         for (String p : parts) {
//             bodyEvent.append(p);
//         }
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(expected, actual, "Sequential appends should be concatenated in the order they were called");
//     }

//     @Test
//     @DisplayName("appendEmptyString: getText() returns empty string (not null)")
//     void appendEmptyString() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         String empty = "";
//         // when
//         bodyEvent.append(empty);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(empty, actual, "Appending an empty string should result in getText() returning an empty string");
//     }

//     @Test
//     @DisplayName("appendNullString: getText() remains null when appending null to a fresh instance")
//     void appendNullString_onFreshInstance() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         // when
//         bodyEvent.append(null);
//         String actual = bodyEvent.getText();
//         // then
//         assertNull(actual, "Appending null to a never‑initialized BodyEvent should leave getText() as null");
//     }

//     @Test
//     @DisplayName("appendNullAfterNonNull: getText() unchanged after appending null")
//     void appendNullAfterNonNull() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         bodyEvent.append("Existing");
//         // when
//         bodyEvent.append(null);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals("Existing", actual, "Appending null after a non‑null value should not modify the stored text");
//     }

//     @Test
//     @DisplayName("appendUnicodeCharacters: Unicode characters are preserved")
//     void appendUnicodeCharacters() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         String unicode = "こんにちは世界🌍";
//         // when
//         bodyEvent.append(unicode);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(unicode, actual, "Unicode characters (including emoji) must be preserved exactly");
//     }

//     @Test
//     @DisplayName("appendWhitespaceOnly: whitespace string is returned unchanged")
//     void appendWhitespaceOnly() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         String whitespace = "   \t\n";
//         // when
//         bodyEvent.append(whitespace);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(whitespace, actual, "A string consisting solely of whitespace should be returned unchanged");
//     }

//     @Test
//     @DisplayName("appendLargeString: handling of a very large string (5,000 'A's)")
//     void appendLargeString() {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         StringBuilder sb = new StringBuilder(5000);
//         for (int i = 0; i < 5000; i++) {
//             sb.append('A');
//         }
//         String largeString = sb.toString();
//         // when
//         bodyEvent.append(largeString);
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals(largeString, actual, "The large string should be stored and returned without alteration");
//         assertEquals(5000, actual.length(), "The length of the returned string should match the appended length");
//     }

//     @Test
//     @DisplayName("appendAfterReset: resetting internal text to null then appending works")
//     void appendAfterReset() throws Exception {
//         // given
//         bodyEvent = new BodyEvent(null, mockLocation);
//         bodyEvent.append("Old");
//         // Use reflection to reset the private 'text' field to null, simulating a reuse scenario.
//         Field textField = BodyEvent.class.getDeclaredField("text");
//         textField.setAccessible(true);
//         textField.set(bodyEvent, null);
//         // sanity check that the reset succeeded
//         assertNull(bodyEvent.getText(), "Pre‑condition: text should be null after reflective reset");
//         // when
//         bodyEvent.append("Reset");
//         String actual = bodyEvent.getText();
//         // then
//         assertEquals("Reset", actual, "After resetting the internal state, a subsequent append should produce the new value");
//     }
}