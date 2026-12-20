package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_stop_11_SBTest {

    @Test
    public void testStop() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout and inject it
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        encoder.setLayout(layout);

        // Start the encoder so that it becomes "started"
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Now stop the encoder
        encoder.stop();

        // Verify that the encoder reports it is no longer started
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());

        // Verify that the layout's stop() method was invoked
        Mockito.verify(layout).stop();
    }
}
