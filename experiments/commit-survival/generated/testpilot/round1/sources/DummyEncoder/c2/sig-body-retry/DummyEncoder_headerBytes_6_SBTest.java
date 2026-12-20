package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() throws Exception {
        // Create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Scenario 1: header is null (default state)
        assertNull("headerBytes() should return null when no header is set", encoder.headerBytes());

        // Scenario 2: header is a non‑null byte array
        byte[] expectedHeader = "dummy-header".getBytes();

        // EncoderBase#setHeader(byte[]) is protected, so we need to make it accessible via reflection
        Method setHeaderMethod = EncoderBase.class.getDeclaredMethod("setHeader", byte[].class);
        setHeaderMethod.setAccessible(true);
        setHeaderMethod.invoke(encoder, (Object) expectedHeader);

        // headerBytes() must return the exact same array instance that was set
        assertSame("headerBytes() should return the same array instance as header()", expectedHeader, encoder.headerBytes());

        // Modifying the returned array should affect the encoder's internal header (since it returns the same reference)
        expectedHeader[0] = (byte) 'D';
        assertArrayEquals("Modified header should be reflected in subsequent calls", expectedHeader, encoder.headerBytes());
    }
}
