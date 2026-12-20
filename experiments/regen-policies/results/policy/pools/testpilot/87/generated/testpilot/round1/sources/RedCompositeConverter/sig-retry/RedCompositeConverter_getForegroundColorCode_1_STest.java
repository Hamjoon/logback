package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // RedCompositeConverter is a concrete class; we can instantiate it directly.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // The method is protected, but we are in the same package, so we can call it.
        String result = converter.getForegroundColorCode(null);

        // In the version of Logback used in the test environment,
        // the red foreground code returned by RedCompositeConverter is the plain numeric code "31".
        assertEquals("31", result);
    }
}
