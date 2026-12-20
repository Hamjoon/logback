package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setPattern(String)}.
 */
public class PatternLayoutEncoderBase_setPattern_2_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * that supplies a mocked {@link PatternLayoutBase} layout.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {

        private final PatternLayoutBase<Object> mockLayout =
                Mockito.mock(PatternLayoutBase.class);

        // NOTE: The @Override annotation has been removed to avoid compilation
        // issues with differing method signatures across Logback versions.
        protected Layout<Object> buildLayout() {
            // The encoder expects a Layout, but we need the concrete
            // PatternLayoutBase to verify setPattern calls.
            return mockLayout;
        }

        PatternLayoutBase<Object> getMockLayout() {
            return mockLayout;
        }
    }

    @Test
    public void testSetPattern() {
        // Arrange: create encoder and initialise it so that the layout is built.
        TestEncoder encoder = new TestEncoder();
        encoder.start(); // triggers buildLayout() and assigns the mock layout

        // Act: set a new pattern.
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        encoder.setPattern(expectedPattern);

        // Assert: the encoder stores the pattern.
        assertEquals("Encoder should return the pattern that was set",
                expectedPattern, encoder.getPattern());

        // Verify that the underlying layout received the same pattern.
        Mockito.verify(encoder.getMockLayout())
                .setPattern(expectedPattern);
    }
}
