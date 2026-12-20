package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoEncoderTest {

    /** 
     * List of public methods in {@link EchoEncoder} (including inherited signatures):
     * <ul>
     *   <li>public byte[] encode(E event)</li>
     *   <li>public byte[] footerBytes()</li>
     *   <li>public byte[] headerBytes()</li>
     *   <li>public boolean isStarted()               // from EncoderBase</li>
     *   <li>public void start()                     // from EncoderBase / LifeCycle</li>
     *   <li>public void stop()                      // from EncoderBase / LifeCycle</li>
     * </ul>
     */

    /*** ---------- BASIC FUNCTIONALITY TESTS ---------- ***/

    @Test
    public void testEncodeSimpleString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "HelloWorld";
        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("encode should append line separator", expected, result);
    }

    @Test
    public void testEncodeEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "";
        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("encode with empty string should return only line separator", expected, result);
    }

    @Test
    public void testEncodeNullEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = null;
        byte[] result = encoder.encode(event);
        // Java concatenation treats null as the literal "null"
        byte[] expected = ("null" + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("encode should handle null event by converting to \"null\"", expected, result);
    }

    @Test
    public void testHeaderBytesWhenNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        assertNull("headerBytes should return null when fileHeader is not set", encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWhenSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "MyHeader";
        byte[] result = encoder.headerBytes();
        assertNotNull("headerBytes should not be null after setting fileHeader", result);
        assertArrayEquals("headerBytes should contain the exact header bytes",
                "MyHeader".getBytes(), result);
    }

    @Test
    public void testHeaderBytesWhenEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] result = encoder.headerBytes();
        assertNotNull("headerBytes should return non‑null (empty) array for empty header", result);
        assertEquals("headerBytes length should be 0 for empty header", 0, result.length);
    }

    @Test
    public void testFooterBytesWhenNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        assertNull("footerBytes should return null when fileFooter is not set", encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "MyFooter";
        byte[] result = encoder.footerBytes();
        assertNotNull("footerBytes should not be null after setting fileFooter", result);
        assertArrayEquals("footerBytes should contain the exact footer bytes",
                "MyFooter".getBytes(), result);
    }

    @Test
    public void testFooterBytesWhenEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] result = encoder.footerBytes();
        assertNotNull("footerBytes should return non‑null (empty) array for empty footer", result);
        assertEquals("footerBytes length should be 0 for empty footer", 0, result.length);
    }

    /*** ---------- EDGE‑CASE & INVARIANT TESTS ---------- ***/

    @Test
    public void testEncodeReturnsNewArrayEachCall() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "repeat";

        byte[] first = encoder.encode(event);
        // Mutate the first array
        first[0] = (byte) ~first[0];

        byte[] second = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();

        // The second call must produce the original, unmodified bytes
        assertArrayEquals("Each encode call should produce a fresh byte array", expected, second);
    }

    @Test
    public void testHeaderBytesImmutability() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "ImmutableHeader";

        byte[] first = encoder.headerBytes();
        first[0] = (byte) ~first[0]; // corrupt the returned array

        byte[] second = encoder.headerBytes();
        assertArrayEquals("headerBytes should return a fresh copy each time", "ImmutableHeader".getBytes(), second);
    }

    @Test
    public void testFooterBytesImmutability() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "ImmutableFooter";

        byte[] first = encoder.footerBytes();
        first[0] = (byte) ~first[0]; // corrupt the returned array

        byte[] second = encoder.footerBytes();
        assertArrayEquals("footerBytes should return a fresh copy each time", "ImmutableFooter".getBytes(), second);
    }

    @Test
    public void testEncodeWithDifferentObjectTypes() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        Object event = new Object() {
            @Override
            public String toString() {
                return "CustomObject";
            }
        };

        byte[] result = encoder.encode(event);
        byte[] expected = ("CustomObject" + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("encode should use the object's toString representation", expected, result);
    }

    /*** ---------- LIFECYCLE METHOD SMOKE TESTS (inherited) ---------- ***/

    @Test
    public void testLifecycleStartStopIsStarted() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // By default the encoder is not started
        assertFalse("Encoder should not be started initially", encoder.isStarted());

        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }
}
