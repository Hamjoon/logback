package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ForegroundCompositeConverterBase#transform(Object, String)}.
 */
public class ForegroundCompositeConverterBase_transform_1_STest {

    @Test
    public void testTransform() {
        // Concrete subclass that exposes the protected transform method
        class TestConverter extends ForegroundCompositeConverterBase<Object> {
            @Override
            protected String getForegroundColorCode(Object event) {
                // For the purpose of this test we always return the red colour code.
                return ANSIConstants.FOREGROUND_RED;
            }

            public String callTransform(Object event, String in) {
                return super.transform(event, in);
            }
        }

        TestConverter converter = new TestConverter();
        String input = "hello";

        // ---------- case 1: a colour option is supplied ----------
        List<String> redOption = Collections.singletonList("red");
        converter.setOptionList(redOption);

        String coloured = converter.callTransform(null, input);
        String expected = ANSIConstants.ESC
                + ANSIConstants.FOREGROUND_RED
                + "m"
                + input
                + ANSIConstants.ESC
                + ANSIConstants.RESET
                + "m";

        assertEquals("The output should be wrapped with the ANSI red foreground code", expected, coloured);

        // ---------- case 2: no colour option (empty list) ----------
        converter.setOptionList(Collections.emptyList());

        String unchanged = converter.callTransform(null, input);
        assertEquals("When no colour option is given the input should be returned unchanged",
                input, unchanged);
    }
}
