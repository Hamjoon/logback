package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_setLayout_2_SBTest {

    @Test
    public void testSetLayout() {
        // Create an encoder instance for String events
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially the layout should be null
        assertNull("Layout should be null before being set", encoder.getLayout());

        // Mock a Layout and set it
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify that the layout was stored correctly
        assertSame("Encoder should return the layout that was set", mockLayout, encoder.getLayout());

        // Setting the layout to null should clear the reference
        encoder.setLayout(null);
        assertNull("Layout should be null after being cleared", encoder.getLayout());
    }
}
