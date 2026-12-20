package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        // Arrange: create a fresh instance of DummyEncoder
        DummyEncoder encoder = new DummyEncoder();

        // By default Logback encoders return a null file header
        assertNull("File header should be null by default", encoder.getFileHeader());

        // Act: set a file header and retrieve it again
        byte[] expectedHeaderBytes = "dummyHeader".getBytes(StandardCharsets.UTF_8);
        encoder.setFileHeader(expectedHeaderBytes);
        byte[] actualHeaderBytes = encoder.getFileHeader();

        // Assert: the header should now be non‑null and match the expected value
        assertNotNull("File header should not be null after being set", actualHeaderBytes);
        assertArrayEquals("File header bytes do not match expected value",
                expectedHeaderBytes, actualHeaderBytes);

        // Optional convenience check as a String
        String actualHeaderString = new String(actualHeaderBytes, StandardCharsets.UTF_8);
        assertEquals("File header string does not match expected value",
                "dummyHeader", actualHeaderString);
    }
}
