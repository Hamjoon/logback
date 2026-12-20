package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setLayout(Layout)}.
 */
public class LayoutWrappingEncoder_setLayout_2_SBTest {

    @Test
    public void testSetLayout() {
        // Arrange: create a mock Layout instance
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout on a fresh encoder instance
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Assert: the encoder should retain the exact layout instance that was set
        assertSame("Encoder should store the layout passed to setLayout()", mockLayout, encoder.getLayout());
        assertNotNull("Encoder.getLayout() should not return null after setLayout()", encoder.getLayout());
    }
}
