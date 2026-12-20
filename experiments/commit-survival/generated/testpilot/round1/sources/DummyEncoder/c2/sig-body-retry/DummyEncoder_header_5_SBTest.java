package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_header_5_SBTest {

    @Test
    public void testHeader() {
        // Create encoder instance
        DummyEncoder encoder = new DummyEncoder();

        // -----------------------------------------------------------------
        // 1. When no file header is set, header() should return an empty array
        // -----------------------------------------------------------------
        byte[] emptyHeader = encoder.header();
        assertEquals("Header should be empty when no fileHeader is configured", 0, emptyHeader.length);

        // -----------------------------------------------------------------
        // 2. When a file header is set, header() should return the header
        //    followed by a line separator, encoded using the encoder's charset
        // -----------------------------------------------------------------
        String fileHeader = "TestHeader";
        encoder.setFileHeader(fileHeader);

        // Ensure the encoder has a non‑null charset (the default for DummyEncoder is null)
        // Using UTF‑8 which is the typical default for Logback tests.
        encoder.setCharset(StandardCharsets.UTF_8);

        byte[] actualHeader = encoder.header();

        // Build the expected string: header + line separator
        String expectedString = fileHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expectedHeader = expectedString.getBytes(encoder.getCharset());

        assertArrayEquals("Header bytes do not match expected value", expectedHeader, actualHeader);
    }
}
