package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#getLayout()}.
 */
public class LayoutWrappingEncoder_getLayout_1_STest {

    @Test
    public void testGetLayout() {
        // Create an encoder instance for a concrete type (String in this case)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", encoder.getLayout());

        // Create a mock Layout and assign it to the encoder
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // The getter must return the exact same instance that was set
        assertSame("getLayout should return the layout that was set via setLayout", mockLayout, encoder.getLayout());
    }
}
