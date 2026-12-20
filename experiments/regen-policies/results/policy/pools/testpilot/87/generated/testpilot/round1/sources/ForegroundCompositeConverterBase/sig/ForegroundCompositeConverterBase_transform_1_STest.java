package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_STest {

    /**
     * Concrete subclass that makes the protected {@code transform} method public
     * so that it can be exercised from the test.
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<Object> {
        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }

        // CompositeConverter requires a non‑null start/stop implementation,
        // but the default behaviour is sufficient for this test.
        @Override
        public void start() { }
        @Override
        public void stop() { }
    }

    @Test
    public void testTransform() {
        TestForegroundCompositeConverter converter = new TestForegroundCompositeConverter();

        // 1. null input string → null result
        assertNull("transform(null, null) should return null", converter.transform(null, null));

        // 2. No color option supplied → input returned unchanged
        converter.setOptionList(Collections.emptyList());
        assertEquals("plain", converter.transform(null, "plain"));

        // 3. Unknown color option → input returned unchanged
        converter.setOptionList(Collections.singletonList("unknownColor"));
        assertEquals("unchanged", converter.transform(null, "unchanged"));

        // 4. Valid color option (red) → ANSI wrapped string
        converter.setOptionList(Collections.singletonList("red"));
        String expected = ANSIConstants.ESC_START + "31" + ANSIConstants.ESC_END
                        + "colored text" + ANSIConstants.RESET;
        assertEquals("red color should be applied", expected,
                converter.transform(null, "colored text"));
    }
}
