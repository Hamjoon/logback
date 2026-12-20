package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RedCompositeConverter#getForegroundColorCode(Object)}.
 */
public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Arrange: create a RedCompositeConverter instance.
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Act: invoke the protected method via reflection.
        // The method does not depend on the event, so we can safely pass null.
        java.lang.reflect.Method method = RedCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        // Assert: the returned ANSI code should be the numeric red foreground code.
        // According to Logback's AnsiConstants, red foreground is "31".
        String expected = "31";
        assertThat("Foreground color code should be the ANSI red code without ESC sequence",
                result, Matchers.equalTo(expected));
    }
}
