package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;

/**
 * Tests the {@code start()} method of {@link EncoderBase}.
 */
public class EncoderBase_start_2_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Encoder with a layout – start() should succeed
        // -------------------------------------------------
        TestEncoder encoderWithLayout = new TestEncoder();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        encoderWithLayout.setLayout(mockLayout);
        encoderWithLayout.start();

        assertTrue("Encoder should be started when a layout is supplied", encoderWithLayout.isStarted());
        assertNull("No error should be recorded when layout is present", encoderWithLayout.errorMessage);

        // -------------------------------------------------
        // 2) Encoder without a layout – start() should fail
        // -------------------------------------------------
        TestEncoder encoderWithoutLayout = new TestEncoder();
        encoderWithoutLayout.start();

        assertFalse("Encoder must not be started when layout is missing", encoderWithoutLayout.isStarted());
        assertEquals("No layout set for the encoder.", encoderWithoutLayout.errorMessage);
    }

    /**
     * Minimal concrete implementation of {@link EncoderBase} that records
     * any error message passed to {@code addError(String)}.
     */
    private static class TestEncoder extends EncoderBase<Object> {

        /** Captures the last error message reported by the encoder. */
        String errorMessage = null;

        /** Expose layout injection for the test. */
        public void setLayout(Layout<Object> layout) {
            this.layout = layout;
        }

        @Override
        public void doEncode(Object event) throws IOException {
            // No-op for the purpose of this test
        }

        @Override
        public void close() throws IOException {
            // No-op for the purpose of this test
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
            super.addError(msg);
        }
    }
}
