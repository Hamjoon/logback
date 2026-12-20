package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoEncoderTest {

    @Test
    public void encodeShouldAppendLineSeparator_ForStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "hello world";

        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();

        assertArrayEquals("Encoded bytes must match the input string plus the line separator", expected, result);
    }

    @Test
    public void encodeShouldUseToString_ForNonStringEvent() {
        EchoEncoder<Integer> encoder = new EchoEncoder<>();
        Integer event = 42;

        byte[] result = encoder.encode(event);
        byte[] expected = (event.toString() + CoreConstants.LINE_SEPARATOR).getBytes();

        assertArrayEquals("Encoded bytes must be the integer's toString value plus the line separator", expected, result);
    }

    @Test
    public void encodeShouldHandleNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        byte[] result = encoder.encode(null);
        // "null" is the result of String concatenation with a null reference
        byte[] expected = ("null" + CoreConstants.LINE_SEPARATOR).getBytes();

        assertArrayEquals("Encoding a null event should produce the string \"null\" followed by the line separator", expected, result);
    }

    @Test
    public void headerBytesShouldReturnNullWhenHeaderIsNotSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = null; // explicit for clarity

        assertNull("headerBytes() must return null when fileHeader is null", encoder.headerBytes());
    }

    @Test
    public void headerBytesShouldReturnExactBytesWhenHeaderIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "HEADER";

        byte[] result = encoder.headerBytes();
        byte[] expected = "HEADER".getBytes();

        assertArrayEquals("headerBytes() must return the exact bytes of the header string", expected, result);
        assertEquals("Header byte array length must match the header string length", expected.length, result.length);
    }

    @Test
    public void headerBytesShouldReturnEmptyArrayWhenHeaderIsEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";

        byte[] result = encoder.headerBytes();

        assertNotNull("headerBytes() must not return null for an empty header string", result);
        assertEquals("Empty header string should produce an empty byte array", 0, result.length);
    }

    @Test
    public void footerBytesShouldReturnNullWhenFooterIsNotSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = null; // explicit

        assertNull("footerBytes() must return null when fileFooter is null", encoder.footerBytes());
    }

    @Test
    public void footerBytesShouldReturnExactBytesWhenFooterIsSet() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";

        byte[] result = encoder.footerBytes();
        byte[] expected = "FOOTER".getBytes();

        assertArrayEquals("footerBytes() must return the exact bytes of the footer string", expected, result);
    }

    @Test
    public void footerBytesShouldReturnEmptyArrayWhenFooterIsEmptyString() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";

        byte[] result = encoder.footerBytes();

        assertNotNull("footerBytes() must not return null for an empty footer string", result);
        assertEquals("Empty footer string should produce an empty byte array", 0, result.length);
    }

    @Test
    public void lifecycleMethodsShouldFollowLifeCycleContract() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // Initially not started
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        // After start()
        encoder.start();
        assertTrue("Encoder should be started after calling start()", encoder.isStarted());

        // After stop()
        encoder.stop();
        assertFalse("Encoder should not be started after calling stop()", encoder.isStarted());
    }

    @Test
    public void encodeShouldProduceNewArrayEachCall() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "repeat";

        byte[] first = encoder.encode(event);
        byte[] second = encoder.encode(event);

        assertNotSame("Each call to encode should return a new byte array instance", first, second);
        assertArrayEquals("Both calls should produce identical content", first, second);
    }
}
