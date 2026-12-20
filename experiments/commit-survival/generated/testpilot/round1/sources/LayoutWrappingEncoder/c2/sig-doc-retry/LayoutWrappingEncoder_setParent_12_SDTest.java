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
        // layout.start() is called from encoder.start(); make it a no‑op
        Mockito.doNothing().when(layout).start();

        // Create the encoder and assign the mocked layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        // Call the method under test
        encoder.setParent(parent);
        // The layout receives the context when the encoder is started
        encoder.start();

        // Verify that the layout received the Context from the parent
        Mockito.verify(layout).setContext(context);
    }
}
