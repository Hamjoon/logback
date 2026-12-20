package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#stop()}.
 */
public class LayoutWrappingEncoder_stop_11_STest {

    @Test
    public void testStop() {
        // Arrange: create a mock Layout and a real encoder instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // Set the mock layout and start the encoder so that it is in the started state
        encoder.setLayout(mockLayout);
        encoder.start();

        // Verify that start() delegated to the layout
        Mockito.verify(mockLayout, Mockito.times(1)).start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Act: stop the encoder
        encoder.stop();

        // Assert: the layout's stop() method should have been invoked and the encoder should be stopped
        Mockito.verify(mockLayout, Mockito.times(1)).stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());
    }
}
