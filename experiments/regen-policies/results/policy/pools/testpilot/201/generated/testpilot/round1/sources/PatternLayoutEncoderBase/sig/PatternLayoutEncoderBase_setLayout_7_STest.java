package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 */
public class PatternLayoutEncoderBase_setLayout_7_STest {

    /**
     * Verifies that {@code setLayout} stores the supplied layout and that
     * {@code getLayout} returns exactly the same instance.
     */
    @Test
    public void testSetLayout() {
        // Arrange: create a concrete encoder (PatternLayoutEncoderBase is abstract)
        TestEncoder encoder = new TestEncoder();

        // Create a mock Layout to pass to setLayout
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout on the encoder
        encoder.setLayout(mockLayout);

        // Assert: the encoder's layout is the same instance that was supplied
        assertSame("The layout returned by getLayout() should be the same instance passed to setLayout()", 
                   mockLayout, encoder.getLayout());
    }

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for instantiation in the test.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<String> {
        @Override
        public void start() {
            // No-op for test
        }

        @Override
        public void stop() {
            // No-op for test
        }
    }
}
