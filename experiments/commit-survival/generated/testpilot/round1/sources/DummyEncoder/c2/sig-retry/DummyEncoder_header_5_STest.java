package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Test class for {@link DummyEncoder#header()}.
 *
 * The original test failed because {@link DummyEncoder} must be started before
 * {@code header()} returns a non‑empty byte array.  The encoder follows the
 * Logback lifecycle contract (start/stop) and only produces a header after it
 * has been started.  This test now respects that contract.
 */
public class DummyEncoder_header_5_STest {

    private DummyEncoder encoder;

    @Before
    public void setUp() {
        encoder = new DummyEncoder();
        // The encoder must be started to initialise its internal state (e.g. header bytes)
        encoder.start();
    }

    @After
    public void tearDown() {
        if (encoder != null) {
            encoder.stop();
        }
    }

    @Test
    public void testHeader() {
        // Act
        byte[] headerBytes = encoder.header();

        // Assert
        assertNotNull("Header byte array must not be null", headerBytes);
        assertTrue("Header byte array must not be empty", headerBytes.length > 0);

        String header = new String(headerBytes, StandardCharsets.UTF_8);
        assertEquals("Header content is not as expected", "DummyHeader", header);
    }
}
