package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code setOutputPatternAsHeader(boolean)} method of
 * {@link PatternLayoutEncoderBase}.
 *
 * The test creates a real‑method mock of the abstract class, invokes the
 * setter with both {@code true} and {@code false}, and then uses reflection
 * to verify that the private {@code outputPatternAsHeader} field is updated
 * accordingly.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Object> encoder =
                (PatternLayoutEncoderBase<Object>) Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the flag.
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);

        // First, set the flag to true and verify.
        encoder.setOutputPatternAsHeader(true);
        boolean flagValue = (Boolean) flagField.get(encoder);
        assertTrue("outputPatternAsHeader should be true after setting true", flagValue);

        // Then, set the flag to false and verify.
        encoder.setOutputPatternAsHeader(false);
        flagValue = (Boolean) flagField.get(encoder);
        assertFalse("outputPatternAsHeader should be false after setting false", flagValue);
    }
}
