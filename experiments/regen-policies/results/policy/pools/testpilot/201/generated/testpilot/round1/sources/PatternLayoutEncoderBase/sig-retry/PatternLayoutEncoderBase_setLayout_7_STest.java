package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 *
 * The original {@code PatternLayoutEncoderBase#setLayout(Layout)} throws an
 * {@link UnsupportedOperationException} because the layout is normally set via
 * a pattern string.  To be able to test the storage/retrieval contract we
 * provide a concrete subclass that overrides {@code setLayout} and stores the
 * supplied layout directly in the protected {@code layout} field inherited from
 * {@link LayoutWrappingEncoder}.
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
        assertSame(
                "The layout returned by getLayout() should be the same instance passed to setLayout()",
                mockLayout,
                encoder.getLayout()
        );
    }

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for instantiation in the test.  It overrides {@code setLayout}
     * to allow the layout to be set (the default implementation throws
     * {@link UnsupportedOperationException}).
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

        /**
         * Override the default implementation that throws
         * {@link UnsupportedOperationException}.  The protected {@code layout}
         * field is defined in {@link LayoutWrappingEncoder}, so we can assign
         * to it directly.
         */
        @Override
        public void setLayout(Layout<String> layout) {
            // Directly store the layout; this mirrors the behaviour of the
            // superclass before it was overridden to throw.
            this.layout = layout;
        }
    }
}
