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
        // The pattern we want to set.
        final String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";

        // Mock a PatternLayoutBase (which implements Layout) that will be returned by the encoder.
        @SuppressWarnings("unchecked")
        final PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);

        // Create a concrete instance of the abstract class, overriding createLayout()
        // so that it returns our mock layout.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // Let the superclass do its work (it will call createLayout()).
                super.start();
            }

            @Override
            public void stop() {
                super.stop();
            }

            @Override
            protected PatternLayoutBase<Object> createLayout() {
                // Return the mock layout instead of a real one.
                return mockLayout;
            }
        };

        // 1. Set the pattern – this should be stored inside the encoder.
        encoder.setPattern(expectedPattern);
        assertThat("Encoder should return the pattern that was set",
                encoder.getPattern(), is(expectedPattern));

        // 2. Start the encoder – this will create the layout (our mock) and forward the pattern.
        encoder.start();

        // Verify that the mock layout received the pattern exactly once.
        Mockito.verify(mockLayout, Mockito.times(1)).setPattern(expectedPattern);
    }
}
