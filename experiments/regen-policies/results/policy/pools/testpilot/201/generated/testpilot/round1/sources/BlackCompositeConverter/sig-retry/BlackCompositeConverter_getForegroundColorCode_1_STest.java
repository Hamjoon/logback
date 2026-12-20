package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BlackCompositeConverter#getForegroundColorCode(Object)}.
 *
 * The {@code getForegroundColorCode} method of {@link BlackCompositeConverter}
 * returns only the numeric part of the ANSI code (e.g. {@code "30"}) rather than
 * the full escape sequence (e.g. {@code "\u001b[30m"}). This test verifies that
 * behavior.
 */
public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a BlackCompositeConverter instance.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package).
        String colorCode = converter.getForegroundColorCode(null);

        // Assert: the returned value should be the numeric ANSI code for black foreground.
        String expected = "30";
        assertThat("Foreground color code should be the numeric ANSI black code", colorCode,
                Matchers.equalTo(expected));
    }
}
