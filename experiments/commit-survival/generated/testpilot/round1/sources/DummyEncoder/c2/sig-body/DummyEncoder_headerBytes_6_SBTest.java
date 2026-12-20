package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Scenario 1: header is null (default state)
        assertNull("headerBytes() should return null when no header is set", encoder.headerBytes());

        // Scenario 2: header is a non‑null byte array
        byte[] expectedHeader = "dummy-header".getBytes();
        // EncoderBase (the superclass of DummyEncoder) provides setHeader(byte[])
        encoder.setHeader(expectedHeader);

        // headerBytes() must return the exact same array instance that was set
        assertSame("headerBytes() should return the same array instance as header()", expectedHeader, encoder.headerBytes());

        // Modifying the returned array should affect the encoder's internal header (since it returns the same reference)
        expectedHeader[0] = (byte) 'D';
        assertEquals("Modified header should be reflected in subsequent calls", expectedHeader, encoder.headerBytes());
    }
}
