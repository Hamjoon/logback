package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IdentityCompositeConverter#transform(Object, String)}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class IdentityCompositeConverter_transform_1_SBTest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the generic converter.
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<Object>();

        // 1. Normal non‑null string should be returned unchanged.
        String input = "Hello, Logback!";
        String result = converter.transform(new Object(), input);
        assertEquals("The transformer should return the original string unchanged.", input, result);

        // 2. Empty string should be returned unchanged.
        String empty = "";
        assertEquals("Empty string must be returned unchanged.", empty,
                converter.transform(null, empty));

        // 3. Null input string should be returned as null (no NPE).
        assertNull("Null input should be returned as null.", converter.transform(Mockito.mock(Object.class), null));

        // 4. Verify that the event argument is truly ignored by passing a mock.
        Object mockEvent = Mockito.mock(Object.class);
        String special = "特殊字符!@#";
        assertEquals("Special characters must be returned unchanged.", special,
                converter.transform(mockEvent, special));
    }
}
