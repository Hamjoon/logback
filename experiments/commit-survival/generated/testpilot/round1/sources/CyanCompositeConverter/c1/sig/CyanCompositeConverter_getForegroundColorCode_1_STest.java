package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create a converter instance (generic type is irrelevant for this test)
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Invoke the protected method (accessible because the test is in the same package)
        String colorCode = converter.getForegroundColorCode(null);

        // Verify that the returned ANSI code is the expected cyan foreground code
        assertNotNull("The color code should not be null", colorCode);
        assertEquals("The ANSI code for cyan foreground is incorrect", "\u001b[36m", colorCode);
        // Additional Hamcrest check (optional but demonstrates usage of imported matchers)
        assertThat(colorCode, Matchers.equalTo("\u001b[36m"));
    }
}
