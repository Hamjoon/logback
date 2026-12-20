package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an anonymous subclass so that the abstract convert method is satisfied.
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // The method is protected but accessible because this test resides in the same package.
        String code = converter.getForegroundColorCode(new Object());

        // According to Logback's implementation, Yellow corresponds to ANSI code "33".
        assertEquals("33", code);
    }
}
