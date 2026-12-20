package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// ch.qos.logback.core.encoder.LayoutWrappingEncoder
// public Layout<E> getLayout()
public class LayoutWrappingEncoder_getLayout_1_STest {

    @Test
    public void testGetLayout() {
        // Create an encoder instance with a concrete generic type
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially, no layout has been set, so getLayout() should return null
        assertNull("Layout should be null before being set", encoder.getLayout());

        // Mock a Layout instance and assign it to the encoder
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // After setting, getLayout() must return the exact instance we supplied
        assertSame("getLayout() should return the layout that was set", mockLayout, encoder.getLayout());
    }
}
