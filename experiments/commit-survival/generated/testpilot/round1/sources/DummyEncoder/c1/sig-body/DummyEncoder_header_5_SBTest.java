package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_header_5_SBTest {

    @Test
    public void testHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // case 1: fileHeader is null → header() should return an empty byte array
        encoder.setFileHeader(null);
        byte[] resultWhenNull = encoder.header();
        assertArrayEquals("Header should be empty when fileHeader is null", new byte[0], resultWhenNull);

        // case 2: fileHeader is a non‑null string → header() should return the string
        // followed by the platform line separator
        String headerString = "MyHeader";
        encoder.setFileHeader(headerString);
        byte[] resultWhenSet = encoder.header();

        String expected = headerString + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);

        assertArrayEquals("Header should contain the fileHeader and a line separator",
                expectedBytes, resultWhenSet);
    }
}
