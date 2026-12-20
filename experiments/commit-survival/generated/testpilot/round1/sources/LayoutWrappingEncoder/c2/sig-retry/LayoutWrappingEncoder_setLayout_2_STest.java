package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setLayout_2_STest {

    @Test
    public void testSetLayout() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Context and assign it to the encoder
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        encoder.setContext(mockContext);

        // Create a mock Layout
        Layout<String> mockLayout = org.mockito.Mockito.mock(Layout.class);

        // Invoke the method under test
        encoder.setLayout(mockLayout);

        // Verify that the layout was stored inside the encoder
        assertSame("Encoder should retain the layout that was set", mockLayout, encoder.getLayout());

        // Verify that the encoder still holds the context we set
        assertSame("Encoder should retain the context that was set", mockContext, encoder.getContext());
    }
}
