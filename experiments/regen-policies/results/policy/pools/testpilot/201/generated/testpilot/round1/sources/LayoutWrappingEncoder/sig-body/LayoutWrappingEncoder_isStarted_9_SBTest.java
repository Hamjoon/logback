package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_isStarted_9_SBTest {

    @Test
    public void testIsStarted() {
        // Create the encoder instance
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Before any configuration it must not be started
        assertFalse("Encoder should not be started before start()", encoder.isStarted());

        // Provide a mock Layout – the encoder requires a layout to start successfully
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Start the encoder and verify that it reports being started
        encoder.start();
        assertTrue("Encoder should be started after start() with layout set", encoder.isStarted());

        // Stop the encoder and verify that it reports not being started any more
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
