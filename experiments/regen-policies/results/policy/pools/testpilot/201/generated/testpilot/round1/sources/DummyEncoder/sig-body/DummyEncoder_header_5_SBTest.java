package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_header_5_SBTest {

    @Test
    public void testHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // -----------------------------------------------------------------
        // 1. When no fileHeader is set, header() should return an empty byte[]
        // -----------------------------------------------------------------
        byte[] emptyResult = encoder.header();
        assertNotNull("Result must not be null", emptyResult);
        assertEquals("Header should be empty when fileHeader is null", 0, emptyResult.length);

        // -----------------------------------------------------------------
        // 2. When a fileHeader is set, header() should return the header
        //    followed by the platform line separator.
        // -----------------------------------------------------------------
        String fileHeader = "TestHeader";
        encoder.setFileHeader(fileHeader);          // DummyEncoder provides a setter for the String header
        byte[] result = encoder.header();

        String expectedString = fileHeader + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expectedString.getBytes();

        assertArrayEquals("Header bytes do not match expected value", expectedBytes, result);
    }
}
