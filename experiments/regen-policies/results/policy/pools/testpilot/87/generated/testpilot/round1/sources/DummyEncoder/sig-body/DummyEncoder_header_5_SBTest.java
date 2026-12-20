package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class DummyEncoder_header_5_SBTest {

    @Test
    public void testHeader() throws Exception {
        // Create encoder instance
        DummyEncoder encoder = new DummyEncoder();

        // -----------------------------------------------------------------
        // 1. When fileHeader is null (default), header() should return an empty
        //    byte array.
        // -----------------------------------------------------------------
        byte[] emptyResult = encoder.header();
        assertEquals("Header should be empty when fileHeader is null", 0, emptyResult.length);

        // -----------------------------------------------------------------
        // 2. When a non‑null fileHeader is supplied, header() must return the
        //    header string followed by a line separator.
        // -----------------------------------------------------------------
        // Use reflection to set the private 'fileHeader' field (DummyEncoder does
        // not expose a public setter in the test sources).
        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        String testHeader = "myTestHeader";
        fileHeaderField.set(encoder, testHeader);

        // Invoke header()
        byte[] actual = encoder.header();

        // Build the expected byte array using the same charset the encoder uses.
        Charset charset = encoder.getCharset(); // EncoderBase provides this accessor
        String expectedString = testHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expected = expectedString.getBytes(charset);

        // Verify the result
        assertArrayEquals("Header bytes do not match expected value", expected, actual);
    }
}
