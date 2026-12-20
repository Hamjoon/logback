package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IdentityCompositeConverter_transform_1_STest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the generic converter
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();

        // Verify that a non‑null input string is returned unchanged
        String input = "sample text";
        String result = converter.transform(new Object(), input);
        assertEquals("The transformer should return the original string unchanged", input, result);

        // Verify that a null input is also returned as null (no transformation)
        String nullResult = converter.transform(new Object(), null);
        assertNull("The transformer should return null when the input is null", nullResult);
    }
}
