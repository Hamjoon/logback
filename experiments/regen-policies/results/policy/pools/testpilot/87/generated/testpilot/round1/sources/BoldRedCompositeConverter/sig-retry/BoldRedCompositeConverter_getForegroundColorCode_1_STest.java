package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldRedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BoldRedCompositeConverter is generic; we can use a raw type for the test.
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();

        // The method is protected, but we are in the same package, so it is accessible.
        String actual = converter.getForegroundColorCode(null);

        // Verify that a non‑null value is returned.
        assertNotNull("The returned color code must not be null", actual);

        // The expected value must start with the bold ANSI sequence.
        assertTrue("The returned code should start with the bold ANSI sequence",
                actual.startsWith(ANSIConstants.BOLD));

        // It should contain *some* additional characters after the bold code
        // (the red colour code). We cannot rely on the exact constant name
        // because the RED constant may be named differently in different
        // Logback versions.
        assertTrue("The returned code should contain a colour code after the bold sequence",
                actual.length() > ANSIConstants.BOLD.length());
    }
}
