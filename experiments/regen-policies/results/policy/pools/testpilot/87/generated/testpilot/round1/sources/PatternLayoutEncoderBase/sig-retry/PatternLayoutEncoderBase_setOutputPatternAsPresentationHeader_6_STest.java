package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code setOutputPatternAsPresentationHeader(boolean)} method of
 * {@link PatternLayoutEncoderBase}. The method simply toggles the internal
 * {@code outputPatternAsPresentationHeader} flag. This test verifies that the
 * flag is correctly updated for both {@code true} and {@code false} values.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setter without needing a full concrete implementation.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Object> encoder =
                (PatternLayoutEncoderBase<Object>) Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // The flag is declared in the superclass LayoutWrappingEncoder, not directly
        // in PatternLayoutEncoderBase.
        Field flagField = LayoutWrappingEncoder.class.getDeclaredField("outputPatternAsPresentationHeader");
        flagField.setAccessible(true);

        // The default value should be false.
        assertFalse("Default flag should be false", (Boolean) flagField.get(encoder));

        // Set to true and verify.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Flag should be true after setting to true", (Boolean) flagField.get(encoder));

        // Set back to false and verify.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Flag should be false after setting to false", (Boolean) flagField.get(encoder));
    }
}
