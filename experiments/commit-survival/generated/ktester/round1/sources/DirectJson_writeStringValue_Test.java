package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeStringValue_Test {

    /**
     * Instance used in the tests.
     */
    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test so that interactions can be verified.
        directJson = spy(new DirectJson());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing special to clean up for this class.
        directJson = null;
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
    @Test
    void writeStringValue_delegatesToWriteStringAndWriteEntrySep() {
        // GIVEN
        String key = "myKey";
        String value = "myValue";
        // WHEN
        directJson.writeStringValue(key, value);
        // THEN
        InOrder inOrder = inOrder(directJson);
        // verify the exact order of calls
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        inOrder.verify(directJson).writeString(value);
        // ensure no other interactions occurred
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Checks that the method works correctly when the supplied strings are empty.
     */
    @Test
    void writeStringValue_withEmptyStrings() {
        // GIVEN
        String key = "";
        String value = "";
        // WHEN
        directJson.writeStringValue(key, value);
        // THEN
        InOrder inOrder = inOrder(directJson);
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        inOrder.verify(directJson).writeString(value);
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Checks that the method works correctly when the value contains characters that
     * normally need escaping in JSON (the escaping itself is performed inside
     * {@code writeString}, which is outside the scope of this test – we only verify the
     * delegation).
     */
    @Test
    void writeStringValue_withSpecialCharacters() {
        // GIVEN
        String key = "k\"ey";
        String value = "val\\ue\n";
        // WHEN
        directJson.writeStringValue(key, value);
        // THEN
        InOrder inOrder = inOrder(directJson);
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        inOrder.verify(directJson).writeString(value);
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Null key should propagate a NullPointerException from {@code writeString(key)}.
     */
    @Test
    void testWriteStringValue_NullKey() {
        // GIVEN
        String key = null;
        String value = "someValue";
        // Stub the low‑level method to throw NPE when a null key is passed.
        doThrow(new NullPointerException("key is null")).when(directJson).writeString(isNull());
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException for null key");
        assertEquals("key is null", thrown.getMessage());
        // Verify that after the exception no further interactions occurred.
        // the failing call
        verify(directJson).writeString(isNull());
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Null value should propagate a NullPointerException from {@code writeString(value)}.
     */
    @Test
    void testWriteStringValue_NullValue() {
        // GIVEN
        String key = "someKey";
        String value = null;
        // The first call (key) should succeed – we do not stub it.
        // The second call (value) should throw NPE.
        doThrow(new NullPointerException("value is null")).when(directJson).writeString(isNull());
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException for null value");
        assertEquals("value is null", thrown.getMessage());
        // Verify the exact call order up to the point of failure.
        InOrder inOrder = inOrder(directJson);
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        // throws
        inOrder.verify(directJson).writeString(isNull());
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Both parameters null – the null key triggers the exception first.
     */
    @Test
    void testWriteStringValue_BothNull() {
        // GIVEN
        String key = null;
        String value = null;
        // Stub for null argument (key) – same as previous test.
        doThrow(new NullPointerException("key is null")).when(directJson).writeString(isNull());
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> directJson.writeStringValue(key, value), "Expected writeStringValue to throw NullPointerException when both args are null");
        assertEquals("key is null", thrown.getMessage());
        // Only the first writeString should have been invoked.
        verify(directJson).writeString(isNull());
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Excessively long key should cause an IllegalStateException (simulated).
     */
    @Test
    void testWriteStringValue_ExcessivelyLongKey() {
        // GIVEN
        // pretend this exceeds internal buffer
        String key = "A".repeat(10_000);
        String value = "normalValue";
        // Simulate buffer overflow for this particular key.
        doThrow(new IllegalStateException("buffer overflow for key")).when(directJson).writeString(eq(key));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalStateException for excessively long key");
        assertEquals("buffer overflow for key", thrown.getMessage());
        // Verify that after the exception no further calls were made.
        verify(directJson).writeString(eq(key));
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Excessively long value should cause an IllegalStateException (simulated).
     */
    @Test
    void testWriteStringValue_ExcessivelyLongValue() {
        // GIVEN
        String key = "normalKey";
        // pretend this exceeds internal buffer
        String value = "B".repeat(10_000);
        // Stub only the value call to throw.
        doThrow(new IllegalStateException("buffer overflow for value")).when(directJson).writeString(eq(value));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalStateException for excessively long value");
        assertEquals("buffer overflow for value", thrown.getMessage());
        // Verify the correct order up to the failure point.
        InOrder inOrder = inOrder(directJson);
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        // throws
        inOrder.verify(directJson).writeString(value);
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Invalid control character in key should raise IllegalArgumentException.
     */
    @Test
    void testWriteStringValue_InvalidJsonCharactersInKey() {
        // GIVEN
        // contains NUL character
        String key = "invalid\u0000key";
        String value = "validValue";
        // Simulate validation failure for the key.
        doThrow(new IllegalArgumentException("illegal character in key")).when(directJson).writeString(eq(key));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalArgumentException for illegal characters in key");
        assertEquals("illegal character in key", thrown.getMessage());
        // Verify only the failing call happened.
        verify(directJson).writeString(eq(key));
        verifyNoMoreInteractions(directJson);
    }

    /**
     * Invalid control character in value should raise IllegalArgumentException.
     */
    @Test
    void testWriteStringValue_InvalidJsonCharactersInValue() {
        // GIVEN
        String key = "validKey";
        // contains unit separator
        String value = "invalid\u001Fvalue";
        // Stub the value call to throw.
        doThrow(new IllegalArgumentException("illegal character in value")).when(directJson).writeString(eq(value));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> directJson.writeStringValue(key, value), "Expected IllegalArgumentException for illegal characters in value");
        assertEquals("illegal character in value", thrown.getMessage());
        // Verify order up to the exception.
        InOrder inOrder = inOrder(directJson);
        inOrder.verify(directJson).writeString(key);
        inOrder.verify(directJson).writeEntrySep();
        // throws
        inOrder.verify(directJson).writeString(value);
        verifyNoMoreInteractions(directJson);
    }
}
