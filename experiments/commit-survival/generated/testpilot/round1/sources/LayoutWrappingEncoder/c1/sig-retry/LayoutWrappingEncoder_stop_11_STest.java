package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link LayoutWrappingEncoder#stop()}.
 */
public class LayoutWrappingEncoder_stop_11_STest {

    @Test
    public void testStop() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // The encoder expects the layout to be started.  Because the mock returns
        // false for isStarted() by default, we have to stub it to return true
        // after start() is called.
        Mockito.doAnswer(invocation -> {
            // after start() is invoked we make isStarted() return true
            Mockito.when(mockLayout.isStarted()).thenReturn(true);
            return null;
        }).when(mockLayout).start();

        // Ensure isStarted() returns true after the above stub is triggered.
        // (Before start() it can return false – the default is fine.)
        encoder.setLayout(mockLayout);

        // Act: start the encoder (so it becomes "started") and then stop it
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();

        // Assert: layout.stop() must be invoked exactly once and encoder must be stopped
        Mockito.verify(mockLayout, Mockito.times(1)).stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());
    }
}
