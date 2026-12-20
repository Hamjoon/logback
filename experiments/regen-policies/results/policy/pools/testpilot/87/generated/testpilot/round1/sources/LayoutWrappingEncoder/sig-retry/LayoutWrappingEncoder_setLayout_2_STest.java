package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setLayout_2_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create encoder and a mock context
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Context mockContext = mock(Context.class);
        encoder.setContext(mockContext);

        // Create a mock Layout that also implements ContextAware
        Layout<String> mockLayout = mock(Layout.class,
                withSettings().extraInterfaces(ContextAware.class));

        // Act: set the layout on the encoder and start the encoder
        encoder.setLayout(mockLayout);
        encoder.start();   // start triggers the context injection into the layout

        // Assert: the layout is stored inside the encoder
        assertSame("Encoder should retain the layout that was set", mockLayout, encoder.getLayout());

        // Verify that the layout (as ContextAware) received the encoder's context exactly once
        verify(((ContextAware) mockLayout), times(1)).setContext(mockContext);
    }
}
