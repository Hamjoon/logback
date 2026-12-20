package ch.qos.logback.core.encoder;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_start_10_STest {

    @Test
    public void testStart() {
        // Arrange: create a mock Layout and a real Context
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = mock(Layout.class);
        ContextBase context = new ContextBase();

        // Create the encoder and wire the mock layout and context
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        encoder.setLayout(mockLayout);

        // Act: invoke start()
        encoder.start();

        // Assert: encoder should be started
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Verify that the layout received a context (the same one we set) and was started
        ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);
        verify(mockLayout, times(1)).setContext(contextCaptor.capture());
        assertSame("Layout should receive the same Context as the encoder", context, contextCaptor.getValue());

        verify(mockLayout, times(1)).start();
    }
}
