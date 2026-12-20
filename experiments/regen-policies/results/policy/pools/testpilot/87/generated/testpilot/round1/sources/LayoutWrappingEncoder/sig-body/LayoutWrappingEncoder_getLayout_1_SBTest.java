package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_getLayout_1_SBTest {

    @Test
    public void testGetLayout() {
        // Create an encoder instance with a generic type (Object)
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // Initially, no layout should be set
        assertNull("Layout should be null before being set", encoder.getLayout());

        // Create a mock Layout and assign it to the encoder
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify that getLayout returns the exact instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, encoder.getLayout());
    }
}
