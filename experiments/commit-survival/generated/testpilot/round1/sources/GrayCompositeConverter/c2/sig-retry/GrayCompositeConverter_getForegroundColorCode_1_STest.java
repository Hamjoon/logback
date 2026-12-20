package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GrayCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrayCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Local subclass that exposes the protected method as public
        class TestConverter extends GrayCompositeConverter<Object> {
            public String getForegroundColorCodePublic(Object event) {
                return super.getForegroundColorCode(event);
            }
        }

        TestConverter converter = new TestConverter();

        // The method does not depend on the event, so we can pass null
        String result = converter.getForegroundColorCodePublic(null);

        // Verify that the returned ANSI code matches the expected gray (bright black) foreground code
        // In Logback the gray foreground is represented by the bright‑black constant.
        assertEquals(ANSIConstants.BLACK_FG_BRIGHT, result);
    }
}
