package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Verify that {@link EchoEncoder#encode(Object)} appends the platform line separator
     * and returns the correct byte representation for various event types.
     */
    @Test
    public void testEncodeWithVariousEvents() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // simple String event
        String eventStr = "HelloWorld";
        byte[] bytesStr = encoder.encode(eventStr);
        String expectedStr = eventStr + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedStr.getBytes(), bytesStr);

        // Integer event – toString() should be used
        Integer eventInt = 12345;
        byte[] bytesInt = encoder.encode(eventInt);
        String expectedInt = eventInt.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedInt.getBytes(), bytesInt);

        // Custom object with overridden toString()
        Object eventObj = new Object() {
            @Override
            public String toString() {
                return "CustomObj";
            }
        };
        byte[] bytesObj = encoder.encode(eventObj);
        String expectedObj = "CustomObj" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedObj.getBytes(), bytesObj);

        // Null event – should become the literal "null"
        byte[] bytesNull = encoder.encode(null);
        String expectedNull = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedNull.getBytes(), bytesNull);
    }

    /**
     * Ensure that each call to {@code encode} returns a new byte array instance.
     */
    @Test
    public void testEncodeReturnsNewArrayEachCall() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        byte[] first = encoder.encode("repeat");
        byte[] second = encoder.encode("repeat");
        assertNotSame("encode should return a new array instance", first, second);
        assertArrayEquals(first, second);
    }

    /**
     * Verify {@link EchoEncoder#headerBytes()} behaviour when header is null,
     * empty or non‑empty.
     */
    @Test
    public void testHeaderBytes() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // default – no header set
        assertNull("headerBytes should be null when fileHeader is null", encoder.headerBytes());

        // empty header
        encoder.fileHeader = "";
        assertNotNull("headerBytes should not be null for empty header", encoder.headerBytes());
        assertEquals("Empty header should yield zero‑length byte array", 0, encoder.headerBytes().length);

        // non‑empty header
        String hdr = "HEADER";
        encoder.fileHeader = hdr;
        byte[] hdrBytes = encoder.headerBytes();
        assertArrayEquals(hdr.getBytes(), hdrBytes);

        // ensure immutability – modifying the source string after call does not affect returned bytes
        encoder.fileHeader = "CHANGED";
        assertArrayEquals(hdr.getBytes(), hdrBytes);
    }

    /**
     * Verify {@link EchoEncoder#footerBytes()} behaviour when footer is null,
     * empty or non‑empty.
     */
    @Test
    public void testFooterBytes() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // default – no footer set
        assertNull("footerBytes should be null when fileFooter is null", encoder.footerBytes());

        // empty footer
        encoder.fileFooter = "";
        assertNotNull("footerBytes should not be null for empty footer", encoder.footerBytes());
        assertEquals("Empty footer should yield zero‑length byte array", 0, encoder.footerBytes().length);

        // non‑empty footer
        String ftr = "FOOTER";
        encoder.fileFooter = ftr;
        byte[] ftrBytes = encoder.footerBytes();
        assertArrayEquals(ftr.getBytes(), ftrBytes);

        // ensure immutability – modifying the source string after call does not affect returned bytes
        encoder.fileFooter = "DIFFERENT";
        assertArrayEquals(ftr.getBytes(), ftrBytes);
    }

    /**
     * Ensure that the encoder does not depend on life‑cycle methods inherited from
     * {@link EncoderBase}. Starting and stopping should not affect encode/header/footer
     * behavior.
     */
    @Test
    public void testLifecycleIrrelevantForEncode() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // without start()
        byte[] beforeStart = encoder.encode("test");
        encoder.start();          // from EncoderBase / LifeCycle
        byte[] afterStart = encoder.encode("test");
        encoder.stop();           // from EncoderBase / LifeCycle
        byte[] afterStop = encoder.encode("test");

        // All results must be identical
        assertArrayEquals(beforeStart, afterStart);
        assertArrayEquals(beforeStart, afterStop);
    }
}
