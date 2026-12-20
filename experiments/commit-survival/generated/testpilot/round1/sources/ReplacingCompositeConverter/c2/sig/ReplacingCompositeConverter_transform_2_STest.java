package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Test for {@link ReplacingCompositeConverter#transform(Object, String)}.
 */
public class ReplacingCompositeConverter_transform_2_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code transform} method.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<Object> {
        String publicTransform(Object event, String in) {
            return transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        // Arrange: create converter, configure regex and replacement, and start it.
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("cat", "dog"));
        converter.start();

        // Act: apply the transformation.
        String input = "The cat sat on the catwalk.";
        String result = converter.publicTransform(null, input);

        // Assert: verify that all occurrences of the regex are replaced.
        String expected = "The dog sat on the dogwalk.";
        assertEquals(expected, result);
    }
}
