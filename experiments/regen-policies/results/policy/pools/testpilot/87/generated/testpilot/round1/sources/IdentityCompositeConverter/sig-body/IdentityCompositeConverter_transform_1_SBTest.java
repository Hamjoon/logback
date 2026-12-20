package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IdentityCompositeConverter_transform_1_SBTest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the abstract IdentityCompositeConverter
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<Object>() {};

        // Test with a regular non‑null string
        String input = "sample text";
        String result = converter.transform(new Object(), input);
        assertEquals("The transform method should return the original string unchanged", input, result);

        // Test with a null string (the method should simply return null)
        String nullResult = converter.transform(new Object(), null);
        assertNull("The transform method should return null when the input is null", nullResult);
    }
}
