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
        // Arrange: create encoder and a mocked layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // The encoder will call layout.isStarted() twice:
        //   1) before starting the layout
        //   2) after the layout.start() call to verify it really started.
        // We return false the first time and true the second time so that the
        // encoder does not treat the layout as failed to start.
        Mockito.when(mockLayout.isStarted()).thenReturn(false, true);

        // No‑op stubs for start/stop – they just need to be invokable.
        Mockito.doNothing().when(mockLayout).start();
        Mockito.doNothing().when(mockLayout).stop();

        encoder.setLayout(mockLayout);

        // Act: start the encoder (which should start the layout) and then stop it
        encoder.start();

        // Verify that the encoder reports being started and that the layout.start()
        // method was indeed invoked exactly once.
        assertTrue("Encoder should be started after start()", encoder.isStarted());
        Mockito.verify(mockLayout, Mockito.times(1)).start();

        // Now stop the encoder
        encoder.stop();

        // Assert: encoder reports not started and layout.stop() was invoked exactly once
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
        Mockito.verify(mockLayout, Mockito.times(1)).stop();
    }
}
