package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class IdentityCompositeConverter_transform_1_STest {

    // Subclass that exposes the protected transform method as public for testing
    private static class TestIdentityCompositeConverter extends IdentityCompositeConverter<Object> {
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        TestIdentityCompositeConverter converter = new TestIdentityCompositeConverter();

        // Normal non‑null input should be returned unchanged
        String input = "sample message";
        String result = converter.transform(new Object(), input);
        assertEquals("The transform method should return the input string unchanged", input, result);

        // Null input should be returned as null (no transformation)
        String nullResult = converter.transform(new Object(), null);
        assertNull("The transform method should return null when the input string is null", nullResult);
    }
}
