package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_SBTest {

    // Local subclass that makes the protected method accessible for testing
    private static class TestConverter extends BlackCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Instantiate the test subclass
        TestConverter converter = new TestConverter();

        // The method does not use the event, so we can pass null or any object
        String result = converter.exposeGetForegroundColorCode(null);

        // Verify that the returned ANSI code matches the expected constant
        assertEquals(ANSIConstants.BLACK_FG, result);
    }
}
