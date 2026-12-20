package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;

/**
 * Tests the {@code transform(E, String)} method of {@link ForegroundCompositeConverterBase}.
 */
public class ForegroundCompositeConverterBase_transform_1_STest {

    /**
     * Concrete subclass that makes the protected {@code transform} method public
     * so it can be exercised from the test.
     *
     * The abstract {@code getForegroundColorCode} method is implemented to
     * return the ANSI colour code for red (31). This satisfies the contract
     * of {@link ForegroundCompositeConverterBase}.
     */
    private static class TestConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            // Return the ANSI colour code for red.
            return "31";
        }

        public String callTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        // Arrange: create the converter and configure it to use the colour "red"
        TestConverter converter = new TestConverter();
        converter.setOptionList(Collections.singletonList("red"));
        converter.start(); // initialise any internal state

        String input = "hello world";

        // Act: invoke the protected transform method via the public wrapper
        String result = converter.callTransform(new Object(), input);

        // Assert: the result must be wrapped with the ANSI escape sequence for red
        // and terminated with the reset sequence.
        String expectedPrefix = "\u001b[31m"; // ANSI escape for red foreground
        String expectedSuffix = "\u001b[0m";  // ANSI reset

        assertThat(result, Matchers.startsWith(expectedPrefix));
        assertThat(result, Matchers.endsWith(expectedSuffix));
        assertThat(result, Matchers.containsString(input));
    }
}
