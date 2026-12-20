package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#getLayout()}.
 */
public class LayoutWrappingEncoder_getLayout_1_STest {

    @Test
    public void testGetLayout() {
        // Create an encoder instance with a generic type (Object is sufficient for the test)
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", encoder.getLayout());

        // Create a mock Layout and assign it to the encoder
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // The getter must return the exact same instance that was set
        assertSame("Getter should return the layout that was set", mockLayout, encoder.getLayout());
    }
}
