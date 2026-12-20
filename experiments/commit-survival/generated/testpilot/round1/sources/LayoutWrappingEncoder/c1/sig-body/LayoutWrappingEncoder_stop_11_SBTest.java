package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        encoder.setLayout(mockLayout);

        // Act: start the encoder (which should start the layout) and then stop it
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
        Mockito.verify(mockLayout, Mockito.times(1)).start();

        encoder.stop();

        // Assert: encoder reports not started and layout.stop() was invoked
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
        Mockito.verify(mockLayout, Mockito.times(1)).stop();
    }
}
