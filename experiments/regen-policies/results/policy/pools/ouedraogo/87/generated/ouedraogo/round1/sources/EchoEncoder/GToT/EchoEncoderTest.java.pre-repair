package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EchoEncoder}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of all public methods.</li>
 *   <li>Basic functional verification of each method.</li>
 *   <li>Edge‑case scenarios (null values, empty strings, custom objects).</li>
 *   <li>Verification of header/footer handling when the internal fields are
 *       {@code null} or empty.</li>
 * </ul>
 *
 * <p>All tests are written using only the API that is visible in the supplied
 * source code and its declared dependencies. No mocking frameworks are used;
 * the class under test is instantiated directly.
 */
public class EchoEncoderTest {

    /* --------------------------------------------------------------------- */
    /*  Public method signatures (extracted from EchoEncoder)                */
    /* --------------------------------------------------------------------- */
    // byte[] encode(E event)
    // byte[] headerBytes()
    // byte[] footerBytes()
    // (inherited) void start()
    // (inherited) void stop()
    // (inherited) boolean isStarted()

    /* --------------------------------------------------------------------- */
    /*  Basic functional tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncodeWithStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "Hello, world!";
        byte[] bytes = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testEncodeWithEmptyStringEvent() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "";
        byte[] bytes = encoder.encode(event);
        String expected = CoreConstants.LINE_SEPARATOR; // empty string + line separator
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testEncodeWithNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        // In Java, null + "text" yields the literal string "nulltext"
        byte[] bytes = encoder.encode(null);
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testEncodeWithCustomObject() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        Object event = new Object() {
            @Override
            public String toString() {
                return "CustomObject";
            }
        };
        byte[] bytes = encoder.encode(event);
        String expected = "CustomObject" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testHeaderBytesWhenNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // fileHeader is null by default (package‑private field)
        assertNull("headerBytes() should return null when fileHeader is null", encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWhenSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // Directly assign because the field is package‑private
        encoder.fileHeader = "HEADER";
        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        assertArrayEquals("HEADER".getBytes(), bytes);
    }

    @Test
    public void testHeaderBytesWhenEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "";
        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    public void testFooterBytesWhenNull() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWhenSet() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "FOOTER";
        byte[] bytes = encoder.footerBytes();
        assertNotNull(bytes);
        assertArrayEquals("FOOTER".getBytes(), bytes);
    }

    @Test
    public void testFooterBytesWhenEmptyString() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileFooter = "";
        byte[] bytes = encoder.footerBytes();
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / lifecycle tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLifecycleMethodsDoNotThrow() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // The inherited lifecycle methods should be callable without
        // throwing exceptions even though the concrete implementation
        // is not visible to us.
        encoder.start();
        assertTrue("Encoder should report started after start()", encoder.isStarted());
        encoder.stop();
        assertFalse("Encoder should report stopped after stop()", encoder.isStarted());
    }

    @Test
    public void testEncodeProducesSameBytesRegardlessOfPlatformCharset() {
        // This test asserts that the conversion uses the platform default charset
        // (the one used by String#getBytes()) by explicitly converting with
        // the same charset and comparing the resulting arrays.
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "Unicode test: \u00A9 \u20AC";
        byte[] actual = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncodeDoesNotModifyInputObject() {
        EchoEncoder<StringBuilder> encoder = new EchoEncoder<>();
        StringBuilder sb = new StringBuilder("mutable");
        byte[] bytes = encoder.encode(sb);
        // The StringBuilder should remain unchanged.
        assertEquals("mutable", sb.toString());
        String expected = "mutable" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testHeaderAndFooterIndependence() {
        EchoEncoder<String> encoder = new EchoEncoder<>();
        encoder.fileHeader = "H";
        encoder.fileFooter = "F";

        byte[] header = encoder.headerBytes();
        byte[] footer = encoder.footerBytes();

        assertArrayEquals("H".getBytes(), header);
        assertArrayEquals("F".getBytes(), footer);
        // Changing one field must not affect the other.
        encoder.fileHeader = "NEW_H";
        assertArrayEquals("F".getBytes(), encoder.footerBytes());
    }
}
