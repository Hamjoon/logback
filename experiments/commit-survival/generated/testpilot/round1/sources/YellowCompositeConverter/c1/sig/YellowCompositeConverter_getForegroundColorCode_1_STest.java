package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class YellowCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A thin wrapper that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableYellowCompositeConverter extends YellowCompositeConverter<Object> {
        String invokeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableYellowCompositeConverter converter = new TestableYellowCompositeConverter();

        // The YellowCompositeConverter should always return the ANSI foreground
        // color code for yellow, which is "33". The event argument is not used,
        // so we can safely pass {@code null}.
        String result = converter.invokeGetForegroundColorCode(null);

        assertEquals("33", result);
    }
}
