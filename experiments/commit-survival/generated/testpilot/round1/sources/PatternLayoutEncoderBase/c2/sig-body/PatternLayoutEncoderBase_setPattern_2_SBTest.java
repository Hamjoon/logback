package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutEncoderBase#setPattern(String)}.
 */
public class PatternLayoutEncoderBase_setPattern_2_SBTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete setPattern method.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Layout<?>> encoder =
                (PatternLayoutEncoderBase<Layout<?>>) Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // First, set a non‑null pattern and verify the internal field is updated.
        String firstPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        encoder.setPattern(firstPattern);

        Field patternField = PatternLayoutEncoderBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object storedPattern = patternField.get(encoder);
        assertEquals("Pattern should be stored correctly after first setPattern call", firstPattern, storedPattern);

        // Next, set a null pattern and verify the field becomes null.
        encoder.setPattern(null);
        Object storedPatternAfterNull = patternField.get(encoder);
        assertNull("Pattern should be null after setting null", storedPatternAfterNull);
    }
}
