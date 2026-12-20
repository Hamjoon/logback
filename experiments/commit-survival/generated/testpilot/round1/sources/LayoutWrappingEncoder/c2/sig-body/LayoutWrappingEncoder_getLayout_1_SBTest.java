package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_getLayout_1_SBTest {

    @Test
    public void testGetLayout() {
        // Create an encoder for a concrete type (String)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially, no layout should be set
        assertNull("Layout should be null before being set", encoder.getLayout());

        // Mock a Layout instance
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Set the mocked layout on the encoder
        encoder.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, encoder.getLayout());
    }
}
