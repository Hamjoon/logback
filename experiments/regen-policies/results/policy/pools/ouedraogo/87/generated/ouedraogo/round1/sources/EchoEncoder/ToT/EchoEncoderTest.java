package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    /** Simple POJO used to verify that {@code encode} relies on {@code toString()} */
    private static class Dummy {
        private final String payload;

        Dummy(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "Dummy:" + payload;
        }
    }

    @Test
    public void encodeShouldAppendLineSeparatorToStringRepresentation() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // normal string
        String msg = "hello world";
        byte[] result = encoder.encode(msg);
        String decoded = new String(result);
        assertEquals(msg + CoreConstants.LINE_SEPARATOR, decoded);
    }

    @Test
    public void encodeHandlesNullEventGracefully() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode(null);
        String decoded = new String(result);
        // null is converted to the literal "null" by string concatenation
        assertEquals("null" + CoreConstants.LINE_SEPARATOR, decoded);
    }

    @Test
    public void encodeUsesCustomObjectToStringImplementation() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        Dummy dummy = new Dummy("payload");
        byte[] result = encoder.encode(dummy);
        String decoded = new String(result);
        assertEquals("Dummy:payload" + CoreConstants.LINE_SEPARATOR, decoded);
    }

    @Test
    public void encodeWorksWithEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode("");
        String decoded = new String(result);
        assertEquals(CoreConstants.LINE_SEPARATOR, decoded);
    }

    @Test
    public void headerBytesReturnsNullWhenHeaderNotSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // fileHeader is package‑private; default value is null
        assertNull(encoder.headerBytes());
    }

    @Test
    public void headerBytesReturnsCorrectBytesWhenHeaderIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "HEADER";

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertArrayEquals("HEADER".getBytes(), header);
    }

    @Test
    public void footerBytesReturnsNullWhenFooterNotSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // fileFooter is package‑private; default value is null
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesReturnsCorrectBytesWhenFooterIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";

        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertArrayEquals("FOOTER".getBytes(), footer);
    }

    @Test
    public void headerAndFooterBytesAreIndependentCopies() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "H";
        encoder.fileFooter = "F";

        byte[] header1 = encoder.headerBytes();
        byte[] footer1 = encoder.footerBytes();

        // Mutate the original strings – this should not affect previously obtained byte arrays
        encoder.fileHeader = "ChangedHeader";
        encoder.fileFooter = "ChangedFooter";

        byte[] header2 = encoder.headerBytes();
        byte[] footer2 = encoder.footerBytes();

        // first arrays must still represent the original values
        assertArrayEquals("H".getBytes(), header1);
        assertArrayEquals("F".getBytes(), footer1);

        // second arrays must reflect the changed values
        assertArrayEquals("ChangedHeader".getBytes(), header2);
        assertArrayEquals("ChangedFooter".getBytes(), footer2);
    }

    @Test
    public void encodeDoesNotModifyInputObject() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        StringBuilder mutable = new StringBuilder("mutable");
        // The encoder works on the object's toString() result, it must not alter the object
        encoder.encode(mutable);
        assertEquals("mutable", mutable.toString());
    }

    @Test
    public void lifecycleMethodsAreAvailable() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // The class inherits LifeCycle; we only verify that the methods exist and can be called
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
