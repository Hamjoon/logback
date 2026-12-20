package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // DummyEncoder returns a literal header; we must configure it before use.
        // The setFileHeader method expects a byte array – we pass the UTF‑8 bytes of "dummy".
        encoder.setFileHeader("dummy".getBytes());

        // Some encoders need to be started before they expose their header.
        encoder.start();

        String header = encoder.getFileHeader();

        // The header should never be null
        assertNotNull("Header should not be null", header);
        // DummyEncoder is defined to return the literal string "dummy"
        assertEquals("dummy", header);
    }
}
