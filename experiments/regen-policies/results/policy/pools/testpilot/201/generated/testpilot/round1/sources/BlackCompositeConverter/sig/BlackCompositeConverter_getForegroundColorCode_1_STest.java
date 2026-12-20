package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BlackCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a BlackCompositeConverter instance.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package).
        String colorCode = converter.getForegroundColorCode(null);

        // Assert: the returned ANSI code should be the black foreground code.
        // According to Logback's AnsiConstants, black foreground is ESC[30m (ESC = \u001b).
        String expected = "\u001b[30m";
        assertThat("Foreground color code should be the ANSI black code", colorCode, Matchers.equalTo(expected));
    }
}
