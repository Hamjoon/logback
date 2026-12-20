package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    @Test
    public void encodeShouldAppendSystemLineSeparator_ToStringValueOfEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // String event
        byte[] result = encoder.encode("hello");
        String expected = "hello" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);

        // Integer event
        result = encoder.encode(42);
        expected = "42" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);

        // Null event – String.valueOf(null) yields "null"
        result = encoder.encode(null);
        expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void encodeShouldReturnNewByteArrayInstanceEachCall() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        byte[] first = encoder.encode("repeat");
        byte[] second = encoder.encode("repeat");
        assertNotSame("Each call must produce a distinct byte array", first, second);
        assertArrayEquals(first, second);
    }

    @Test
    public void headerBytesShouldReturnNullWhenHeaderIsNotSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = null; // explicit, though default is null
        assertNull("headerBytes must return null when fileHeader is null", encoder.headerBytes());
    }

    @Test
    public void headerBytesShouldReturnExactBytesOfHeader() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "HEADER_CONTENT";

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertArrayEquals("HEADER_CONTENT".getBytes(), header);
    }

    @Test
    public void headerBytesShouldHandleEmptyStringHeader() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void footerBytesShouldReturnNullWhenFooterIsNotSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = null;
        assertNull("footerBytes must return null when fileFooter is null", encoder.footerBytes());
    }

    @Test
    public void footerBytesShouldReturnExactBytesOfFooter() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER_CONTENT";

        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertArrayEquals("FOOTER_CONTENT".getBytes(), footer);
    }

    @Test
    public void footerBytesShouldHandleEmptyStringFooter() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertEquals(0, footer.length);
    }

    @Test
    public void lifecycleMethodsShouldDelegateToEncoderBase() {
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // By default a newly constructed EncoderBase is not started
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        // Start it and verify the state changes
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        // Stop it and verify the state changes back
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
