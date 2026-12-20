package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 */
public class PatternLayoutEncoderBase_setLayout_7_STest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutEncoderBase} so that we can
     * instantiate it and invoke the protected {@code setLayout} method.
     *
     * @param <E> the type of the event
     */
    private static class DummyEncoder<E> extends PatternLayoutEncoderBase<E> {
        // No‑op implementations – the test does not depend on start/stop behaviour.
        @Override
        public void start() {
            // intentionally empty
        }

        @Override
        public void stop() {
            // intentionally empty
        }

        /**
         * {@inheritDoc}
         *
         * The real implementation creates a {@link Layout}. For the purpose of
         * this test we simply return a mock, because the layout creation logic is not
         * under test here.
         */
        @Override
        protected Layout<E> createLayout() {
            @SuppressWarnings("unchecked")
            Layout<E> mockLayout = (Layout<E>) Mockito.mock(Layout.class);
            return mockLayout;
        }
    }

    @Test
    public void testSetLayout() {
        // Arrange: create a dummy encoder and a mock layout
        DummyEncoder<String> encoder = new DummyEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // Act: set the mock layout on the encoder
        encoder.setLayout(mockLayout);

        // Assert: the encoder should now return the same layout instance
        Layout<String> retrievedLayout = encoder.getLayout();
        assertSame(
                "The layout returned by getLayout() should be the one set via setLayout()",
                mockLayout,
                retrievedLayout);

        // Additionally, verify that no unexpected interactions have occurred with the mock
        Mockito.verifyNoMoreInteractions(mockLayout);
    }
}
