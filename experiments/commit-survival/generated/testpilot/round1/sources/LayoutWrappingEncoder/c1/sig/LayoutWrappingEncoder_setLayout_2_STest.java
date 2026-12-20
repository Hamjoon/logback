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
        // Create a mock Layout and a mock Context
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        Context mockContext = Mockito.mock(Context.class);

        // Instantiate the encoder and assign the mock context
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(mockContext);

        // Initially the layout should be null
        assertNull("Layout should be null before setting", encoder.getLayout());

        // Set the layout and verify the internal state and interaction
        encoder.setLayout(mockLayout);
        assertSame("Encoder should return the layout that was set", mockLayout, encoder.getLayout());
        Mockito.verify(mockLayout).setContext(mockContext);

        // Reset interactions to verify the next call does not trigger additional calls
        Mockito.reset(mockLayout);

        // Setting a null layout should clear the reference and not interact with the previous layout
        encoder.setLayout(null);
        assertNull("Layout should be null after setting null", encoder.getLayout());
        Mockito.verifyZeroInteractions(mockLayout);
    }
}
