package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#start()}.
 */
public class LayoutWrappingEncoder_start_10_STest {

    @Test
    public void testStart() {
        // ----- case 1: layout is provided -----
        // Create a mock Layout
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        // Create the encoder and inject the mock layout
        LayoutWrappingEncoder<String> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setLayout(mockLayout);

        // Invoke start()
        encoderWithLayout.start();

        // Verify that the layout's start() method was NOT called (LayoutWrappingEncoder does not start the layout)
        Mockito.verify(mockLayout, Mockito.never()).start();

        // The encoder should now be marked as started
        assertTrue("Encoder should be started when a layout is set", encoderWithLayout.isStarted());

        // ----- case 2: layout is NOT provided (null) -----
        LayoutWrappingEncoder<String> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        // No layout is set; start should fail gracefully
        encoderWithoutLayout.start();

        // The encoder must not be marked as started
        assertFalse("Encoder should NOT be started when layout is null", encoderWithoutLayout.isStarted());

        // Ensure that no interaction with a layout occurs (there is none)
        // (nothing to verify here – the test simply ensures the start() guard works)
    }
}
