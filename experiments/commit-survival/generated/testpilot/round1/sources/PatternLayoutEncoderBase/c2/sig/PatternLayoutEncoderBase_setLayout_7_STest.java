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

    @Test
    public void testSetLayout() {
        // Arrange: create encoder and a mock layout.
        TestEncoder encoder = new TestEncoder();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout on the encoder.
        encoder.setLayout(mockLayout);

        // Assert: the encoder should return the same layout instance.
        assertSame("Encoder should return the layout that was set", mockLayout, encoder.getLayout());

        // Verify that setLayout does not trigger any interaction with the layout
        // (e.g., it should not start or stop the layout automatically).
        Mockito.verifyNoInteractions(mockLayout);
    }
}
