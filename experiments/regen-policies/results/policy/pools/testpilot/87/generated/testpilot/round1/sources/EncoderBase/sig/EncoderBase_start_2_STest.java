package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EncoderBase_start_2_STest {

    // Minimal concrete implementation of EncoderBase for testing purposes.
    private static class TestEncoder extends EncoderBase<String> {
        @Override
        public byte[] encode(String event) {
            return new byte[0];
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a mock Layout and an encoder instance with that layout.
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        TestEncoder encoder = new TestEncoder();
        encoder.setLayout(mockLayout);

        // Act: start the encoder.
        encoder.start();

        // Assert: the layout's start() method should have been invoked exactly once,
        // and the encoder should report that it is started.
        verify(mockLayout, times(1)).start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());
    }
}
