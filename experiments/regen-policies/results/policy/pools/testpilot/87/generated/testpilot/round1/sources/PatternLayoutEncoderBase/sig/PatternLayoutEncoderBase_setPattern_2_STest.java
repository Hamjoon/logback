package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setPattern(String)}.
 */
public class PatternLayoutEncoderBase_setPattern_2_STest {

    /**
     * Verifies that {@code setPattern} stores the pattern internally and forwards it to the
     * underlying {@link PatternLayoutBase} layout when a layout has been set.
     */
    @Test
    public void testSetPattern() {
        // Create a concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() { /* no‑op for test */ }
            @Override
            public void stop() { /* no‑op for test */ }
        };

        // Mock a PatternLayoutBase (which implements Layout) and inject it.
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);
        encoder.setLayout(mockLayout);

        // The pattern we want to set.
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";

        // Invoke the method under test.
        encoder.setPattern(expectedPattern);

        // 1. The encoder must retain the pattern (via its public getter).
        assertThat("Encoder should return the pattern that was set", encoder.getPattern(), is(expectedPattern));

        // 2. The layout (if present) must receive the same pattern.
        Mockito.verify(mockLayout, Mockito.times(1)).setPattern(expectedPattern);
    }
}
