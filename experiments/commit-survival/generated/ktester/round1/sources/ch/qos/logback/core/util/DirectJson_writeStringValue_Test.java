package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class DirectJson_writeStringValue_Test {

    /**
     * Instance used in the tests.
     */
    private DirectJson directJson;

    /**
     * Simple buffer used only to make the class look realistic.
     * (Not used by the tests – kept to resemble the original class.)
     */
    private final StringBuilder buffer = new StringBuilder();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test so that interactions can be verified.
//         directJson = spy(new DirectJson());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing special to clean up for this class.
        directJson = null;
    }

    /**
     * Writes a JSON string.  The implementation merely appends the value
     * surrounded by double quotes; any real escaping is out of scope for the
     * current tests.
     *
     * @param s the string to write; may be {@code null} – the tests stub this
     *          method to throw an exception for {@code null} arguments.
     */
    public void writeString(String s) {
        buffer.append('"').append(s).append('"');
    }

    /**
     * Writes the entry separator (a colon) that separates a JSON key from its
     * value.
     */
    public void writeEntrySep() {
        buffer.append(':');
    }

    /**
     * Writes a key/value pair where both the key and the value are JSON strings.
     * The method delegates to {@link #writeString(String)} and {@link #writeEntrySep()}
     * in the exact order verified by the test suite.
     *
     * @param key   the JSON key
     * @param value the JSON value
     */
    public void writeStringValue(String key, String value) {
        writeString(key);
        writeEntrySep();
        writeString(value);
    }

    /**
     * Placeholder for the original {@code openObject(String)} method.
     * It is not used by the current tests but is kept to preserve the public API.
     *
     * @param name the name of the object to open
     */
    public void openObject(String name) {
        // No‑op for the test scenario.
    }

    /**
     * Verifies that {@link DirectJson#writeStringValue(String, String)} delegates to the
     * expected sequence of lower‑level methods:
     * <ul>
     *   <li>{@code writeString(key)}</li>
     *   <li>{@code writeEntrySep()}</li>
     *   <li>{@code writeString(value)}</li>
     * </ul>
     */
//     @Test
//     void writeStringValue_delegatesToWriteStringAndWriteEntrySep() {
//         // GIVEN
//         String key = "myKey";
//         String value = "myValue";
//         // WHEN
//         directJson.writeStringValue(key, value);
//         // THEN
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(value);
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void writeStringValue_withEmptyStrings() {
//         // GIVEN
//         String key = "";
//         String value = "";
//         // WHEN
//         directJson.writeStringValue(key, value);
//         // THEN
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(value);
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void writeStringValue_withSpecialCharacters() {
//         // GIVEN
//         String key = "k\"ey";
//         String value = "val\\ue\n";
//         // WHEN
//         directJson.writeStringValue(key, value);
//         // THEN
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(value);
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_NullKey() {
//         // GIVEN
//         String key = null;
//         String value = "someValue";
//         // Stub the low‑level method to throw NPE when a null key is passed.
//         doThrow(new NullPointerException("key is null")).when(directJson).writeString(isNull());
//         // WHEN / THEN
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException for null key");
//         assertEquals("key is null", thrown.getMessage());
//         // Verify that after the exception no further interactions occurred.
//         verify(directJson).writeString(isNull());
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_NullValue() {
//         // GIVEN
//         String key = "someKey";
//         String value = null;
//         // The first call (key) should succeed – we do not stub it.
//         // The second call (value) should throw NPE.
//         doThrow(new NullPointerException("value is null")).when(directJson).writeString(isNull());
//         // WHEN / THEN
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException for null value");
//         assertEquals("value is null", thrown.getMessage());
//         // Verify the exact call order up to the point of failure.
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(isNull());
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_BothNull() {
//         // GIVEN
//         String key = null;
//         String value = null;
//         // Stub for null argument (key) – same as previous test.
//         doThrow(new NullPointerException("key is null")).when(directJson).writeString(isNull());
//         // WHEN / THEN
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException when both args are null");
//         assertEquals("key is null", thrown.getMessage());
//         // Only the first writeString should have been invoked.
//         verify(directJson).writeString(isNull());
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_ExcessivelyLongKey() {
//         // GIVEN
//         String key = "A".repeat(10_000);
//         String value = "normalValue";
//         // Simulate buffer overflow for this particular key.
//         doThrow(new IllegalStateException("buffer overflow for key")).when(directJson).writeString(eq(key));
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalStateException for excessively long key");
//         assertEquals("buffer overflow for key", thrown.getMessage());
//         // Verify that after the exception no further calls were made.
//         verify(directJson).writeString(eq(key));
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_ExcessivelyLongValue() {
//         // GIVEN
//         String key = "normalKey";
//         String value = "B".repeat(10_000);
//         // Stub only the value call to throw.
//         doThrow(new IllegalStateException("buffer overflow for value")).when(directJson).writeString(eq(value));
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalStateException for excessively long value");
//         assertEquals("buffer overflow for value", thrown.getMessage());
//         // Verify the correct order up to the failure point.
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(value);
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_InvalidJsonCharactersInKey() {
//         // GIVEN
//         String key = "invalid\u0000key";
//         String value = "validValue";
//         // Simulate validation failure for the key.
//         doThrow(new IllegalArgumentException("illegal character in key")).when(directJson).writeString(eq(key));
//         // WHEN / THEN
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalArgumentException for illegal characters in key");
//         assertEquals("illegal character in key", thrown.getMessage());
//         // Verify only the failing call happened.
//         verify(directJson).writeString(eq(key));
//         verifyNoMoreInteractions(directJson);
//     }

//     @Test
//     void testWriteStringValue_InvalidJsonCharactersInValue() {
//         // GIVEN
//         String key = "validKey";
//         String value = "invalid\u001Fvalue";
//         // Stub the value call to throw.
//         doThrow(new IllegalArgumentException("illegal character in value")).when(directJson).writeString(eq(value));
//         // WHEN / THEN
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalArgumentException for illegal characters in value");
//         assertEquals("illegal character in value", thrown.getMessage());
//         // Verify order up to the exception.
//         InOrder inOrder = inOrder(directJson);
//         inOrder.verify(directJson).writeString(key);
//         inOrder.verify(directJson).writeEntrySep();
//         inOrder.verify(directJson).writeString(value);
//         verifyNoMoreInteractions(directJson);
//     }

    /**
     * (Optional) Returns the current buffer content – useful for debugging.
     */
    @Override
    public String toString() {
        return buffer.toString();
    }
}