package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_setParent_12_SDTest {

    @Test
    public void testSetParent() {
        // Mock the ContextAware parent and its Context
        ContextAware parent = Mockito.mock(ContextAware.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(parent.getContext()).thenReturn(context);

        // Mock a Layout that the encoder will wrap
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);

        // Create the encoder and assign the mocked layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        // Call the method under test
        encoder.setParent(parent);

        // Verify that the layout received the Context from the parent
        Mockito.verify(layout).setContext(context);
    }
}
