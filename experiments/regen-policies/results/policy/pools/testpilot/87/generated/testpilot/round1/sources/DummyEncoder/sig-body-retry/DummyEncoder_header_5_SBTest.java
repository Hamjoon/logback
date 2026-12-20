package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_header_5_SBTest {

    @Test
    public void testHeader() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create encoder instance and configure a deterministic charset.
        // -----------------------------------------------------------------
        DummyEncoder encoder = new DummyEncoder();
        // EncoderBase (the superclass of DummyEncoder) provides a public
        // setter for the charset.  Using UTF‑8 guarantees that the expected
        // byte array is reproducible on every platform.
        encoder.setCharset(StandardCharsets.UTF_8);

        // When fileHeader is null (the default), header() must return an empty
        // byte array.
        byte[] emptyResult = encoder.header();
        assertEquals("Header should be empty when fileHeader is null", 0, emptyResult.length);

        // -----------------------------------------------------------------
        // 2. Supply a non‑null fileHeader via reflection (DummyEncoder does not
        //    expose a public setter) and verify that header() returns the
        //    header string followed by the line separator.
        // -----------------------------------------------------------------
        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        String testHeader = "myTestHeader";
        fileHeaderField.set(encoder, testHeader);

        // Invoke header()
        byte[] actual = encoder.header();

        // Build the expected byte array using the same charset the encoder uses.
        Charset charset = encoder.getCharset(); // now guaranteed non‑null
        String expectedString = testHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expected = expectedString.getBytes(charset);

        // Verify the result
        assertArrayEquals("Header bytes do not match expected value", expected, actual);
    }
}
