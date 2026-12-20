package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // 1. Encoder without a layout should not be started.
        LayoutWrappingEncoder<String> encoderNoLayout = new LayoutWrappingEncoder<>();
        assertFalse("Encoder without layout must be not started", encoderNoLayout.isStarted());

        // 2. Encoder with a layout that reports started should be started after start().
        Layout<String> layoutStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutStarted.isStarted()).thenReturn(true);
        LayoutWrappingEncoder<String> encoderStarted = new LayoutWrappingEncoder<>();
        encoderStarted.setLayout(layoutStarted);
        encoderStarted.start();
        assertTrue("Encoder with a started layout must be started", encoderStarted.isStarted());

        // 3. Encoder with a layout that reports not started is still started after start()
        // because LayoutWrappingEncoder.start() starts the layout and then starts itself.
        Layout<String> layoutNotStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutNotStarted.isStarted()).thenReturn(false);
        LayoutWrappingEncoder<String> encoderNotStarted = new LayoutWrappingEncoder<>();
        encoderNotStarted.setLayout(layoutNotStarted);
        encoderNotStarted.start();
        assertTrue("Encoder with a non‑started layout must be started after start()", encoderNotStarted.isStarted());
    }
}
