package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setLayout(Layout)}.
 */
public class LayoutWrappingEncoder_setLayout_2_STest {

    @Test
    public void testSetLayout() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // Set the layout first
        encoder.setLayout(mockLayout);

        // Mock a Context and inject it into the encoder *after* the layout is set
        Context mockContext = Mockito.mock(Context.class);
        encoder.setContext(mockContext);

        // The encoder should now return the same layout instance
        assertSame("Encoder should retain the layout that was set", mockLayout, encoder.getLayout());

        // The layout must have been given the same context as the encoder
        Mockito.verify(mockLayout).setContext(mockContext);

        // Setting a null layout should clear the reference without throwing
        encoder.setLayout(null);
        assertNull("Encoder layout should be null after setting null", encoder.getLayout());
    }
}
