package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Test class for {@link DummyEncoder#header()}.
 */
public class DummyEncoder_header_5_STest {

    @Test
    public void testHeader() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] headerBytes = encoder.header();

        // Assert
        assertNotNull("Header byte array must not be null", headerBytes);
        assertTrue("Header byte array must not be empty", headerBytes.length > 0);

        String header = new String(headerBytes, StandardCharsets.UTF_8);
        assertEquals("Header content is not as expected", "DummyHeader", header);
    }
}
