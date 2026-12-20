package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class ForegroundCompositeConverterBase_transform_1_STest {

    /**
     * Concrete subclass that makes the protected {@code transform} method public
     * so that it can be exercised from the test, and provides a minimal
     * implementation of the abstract {@code getForegroundColorCode} method.
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        public String transform(Object event, String in) {
            return super.transform(event, in);
        }

        // Minimal implementation required by the abstract base class.
        // It maps a few colour names to their ANSI colour codes.
        @Override
        protected String getForegroundColorCode(Object event) {
            List<String> options = getOptionList();
            if (options == null || options.isEmpty()) {
                return null;
            }
            String colour = options.get(0).toLowerCase();
            switch (colour) {
                case "black":   return "30";
                case "red":     return "31";
                case "green":   return "32";
                case "yellow":  return "33";
                case "blue":    return "34";
                case "magenta": return "35";
                case "cyan":    return "36";
                case "white":   return "37";
                default:        return null; // unknown colour
            }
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

        // 2. No colour option supplied → input returned unchanged
        converter.setOptionList(Collections.emptyList());
        assertEquals("plain", converter.transform(null, "plain"));

        // 3. Unknown colour option → input returned unchanged
        converter.setOptionList(Collections.singletonList("unknownColor"));
        assertEquals("unchanged", converter.transform(null, "unchanged"));

        // 4. Valid colour option (red) → ANSI wrapped string
        converter.setOptionList(Collections.singletonList("red"));
        String expected = ANSIConstants.ESC_START + "31" + ANSIConstants.ESC_END
                        + "colored text" + ANSIConstants.RESET;
        assertEquals("red colour should be applied", expected,
                converter.transform(null, "colored text"));
    }
}
