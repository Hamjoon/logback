package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_getLayout_1_STest {

    @Test
    public void testGetLayout() {
        // Create an encoder instance
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", encoder.getLayout());

        // Create a mock Layout and set it on the encoder
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // After setting, getLayout should return the same instance
        assertSame("getLayout should return the layout that was set", mockLayout, encoder.getLayout());
    }
}
