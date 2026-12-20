package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link PatternLayoutEncoderBase#setPattern(String)}.
 */
public class PatternLayoutEncoderBase_setPattern_2_STest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {};

        // Mock a PatternLayoutBase (which implements Layout) so we can verify the interaction.
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);

        // Inject the mock layout into the encoder via reflection (setLayout is unsupported).
        Field layoutField = LayoutWrappingEncoder.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(encoder, mockLayout);

        // Define the pattern to set.
        String expectedPattern = "%msg%n";

        // Call the method under test.
        encoder.setPattern(expectedPattern);

        // Verify that the layout received the same pattern.
        Mockito.verify(mockLayout).setPattern(expectedPattern);

        // Additionally, assert that the encoder stored the pattern in its private field.
        Field patternField = PatternLayoutEncoderBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object actualPattern = patternField.get(encoder);
        assertEquals("Encoder should store the pattern internally", expectedPattern, actualPattern);
    }
}
