package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IdentityCompositeConverter_transform_1_STest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the generic IdentityCompositeConverter
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();

        // Normal (non‑null) input should be returned unchanged
        String input = "sample input";
        String result = converter.transform(new Object(), input);
        assertEquals("The transform method should return the original string unchanged", input, result);

        // Null input should be propagated as null
        assertNull("The transform method should return null when the input string is null",
                converter.transform(new Object(), null));
    }
}
