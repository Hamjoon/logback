package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#stop()}.
 */
public class LayoutWrappingEncoder_stop_11_SBTest {

    @Test
    public void testStop() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);

        // The encoder checks layout.isStarted() before invoking stop().
        // Make the mock report that it is started so that stop() will be called.
        Mockito.when(mockLayout.isStarted()).thenReturn(true);

        encoder.setLayout(mockLayout);

        // Act: start the encoder (which should start the layout) and then stop it
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();

        // Assert: encoder reports not started and layout's stop() was invoked
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
        Mockito.verify(mockLayout).stop();
    }
}
