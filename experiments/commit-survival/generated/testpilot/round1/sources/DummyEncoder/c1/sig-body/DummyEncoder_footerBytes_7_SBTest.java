package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#footerBytes()}.
 */
public class DummyEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        // Create a fresh encoder – no footer set yet.
        DummyEncoder encoder = new DummyEncoder();

        // When no footer is configured the method must return null.
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());

        // Configure a footer and verify that the returned byte array matches the encoded string.
        String footer = "Test Footer";
        encoder.setFileFooter(footer);

        byte[] footerBytes = encoder.footerBytes();
        assertNotNull("footerBytes() should not return null after a footer is set", footerBytes);

        // EncoderBase.encodeString uses the encoder's charset (default UTF‑8 in Logback).
        // We replicate the expected encoding here.
        byte[] expected = footer.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded footer bytes do not match expected UTF‑8 representation", expected, footerBytes);
    }
}
