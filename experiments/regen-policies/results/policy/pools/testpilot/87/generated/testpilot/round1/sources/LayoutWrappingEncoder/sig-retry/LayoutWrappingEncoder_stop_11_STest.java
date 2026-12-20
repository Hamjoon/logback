package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#stop()}.
 */
public class LayoutWrappingEncoder_stop_11_STest {

    @Test
    public void testStop() {
        // Create a mock Layout
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // Stub the methods that LayoutWrappingEncoder interacts with
        Mockito.doNothing().when(mockLayout).setContext(Mockito.any(Context.class));
        Mockito.doNothing().when(mockLayout).start();
        Mockito.when(mockLayout.isStarted()).thenReturn(true);
        Mockito.doNothing().when(mockLayout).stop();

        // Create the encoder and inject the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Start the encoder – it should become started because the mock layout reports started
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Invoke stop()
        encoder.stop();

        // Verify that the layout's stop() method was called exactly once
        Mockito.verify(mockLayout, Mockito.times(1)).stop();

        // After stop, the encoder must no longer be started
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
