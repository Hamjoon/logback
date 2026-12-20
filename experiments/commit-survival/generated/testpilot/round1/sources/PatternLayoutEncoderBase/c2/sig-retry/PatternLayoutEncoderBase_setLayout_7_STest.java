package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 */
public class PatternLayoutEncoderBase_setLayout_7_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for testing the {@code setLayout} method.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public byte[] encode(Object event) {
            // No real encoding needed for this test.
            return new byte[0];
        }
    }

    /**
     * {@link PatternLayoutEncoderBase#setLayout(Layout)} is not supported and must
     * throw an {@link UnsupportedOperationException}. This test verifies that the
     * exception is indeed thrown.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutThrowsUnsupportedOperationException() {
        // Arrange: create encoder and a mock layout.
        TestEncoder encoder = new TestEncoder();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Act: attempt to set the layout on the encoder.
        // The call must throw UnsupportedOperationException.
        encoder.setLayout(mockLayout);
    }
}
