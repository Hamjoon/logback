package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RedCompositeConverter#getForegroundColorCode(Object)}.
 */
public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a RedCompositeConverter instance.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Act: invoke the protected method via reflection (since it's protected).
        // The method does not depend on the event, so we can safely pass null.
        String result;
        try {
            java.lang.reflect.Method method = RedCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            method.setAccessible(true);
            result = (String) method.invoke(converter, (Object) null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getForegroundColorCode via reflection", e);
        }

        // Assert: the returned ANSI code should be the standard red foreground code.
        // According to Logback's AnsiConstants, red foreground is "\u001b[31m".
        String expected = "\u001b[31m";
        assertThat("Foreground color code should be the ANSI red code", result, Matchers.equalTo(expected));
    }
}
