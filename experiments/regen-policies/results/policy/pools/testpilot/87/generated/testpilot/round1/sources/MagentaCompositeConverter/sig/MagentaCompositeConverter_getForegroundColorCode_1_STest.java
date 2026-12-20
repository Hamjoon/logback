package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Subclass that makes the protected method public for testing
        class TestConverter extends MagentaCompositeConverter<Object> {
            @Override
            public String getForegroundColorCode(Object event) {
                return super.getForegroundColorCode(event);
            }
        }

        TestConverter converter = new TestConverter();

        // The method does not depend on the event, so we can pass any object (or null)
        String fgCode = converter.getForegroundColorCode(new Object());

        // According to Logback's implementation, magenta foreground color code is "35"
        assertEquals("35", fgCode);
    }
}
