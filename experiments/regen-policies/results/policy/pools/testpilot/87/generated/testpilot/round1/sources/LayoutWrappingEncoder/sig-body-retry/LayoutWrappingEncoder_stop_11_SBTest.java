package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_stop_11_SBTest {

    @Test
    public void testStop() {
        // Arrange: create a mock Layout and a LayoutWrappingEncoder that uses it
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        // make the mock behave like a started layout so that the encoder will try to stop it
        Mockito.doNothing().when(mockLayout).start();
        Mockito.when(mockLayout.isStarted()).thenReturn(true);
        Mockito.doNothing().when(mockLayout).stop();

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Act: start the encoder (so that it becomes "started") and then stop it
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();

        // Assert: verify that the layout's stop() method was invoked and the encoder is no longer started
        Mockito.verify(mockLayout).stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
