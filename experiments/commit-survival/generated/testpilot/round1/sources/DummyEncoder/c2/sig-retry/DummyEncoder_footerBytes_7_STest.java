package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        byte[] expected = "footer".getBytes(StandardCharsets.UTF_8);
        // Configure the encoder with the expected footer bytes
        encoder.setFooter(expected);

        // Act
        byte[] footer = encoder.footerBytes();

        // Assert
        assertNotNull("footerBytes() should not return null", footer);
        assertArrayEquals("footerBytes() should return the expected byte sequence", expected, footer);
        // Additional sanity check: length should match
        assertEquals("footer length should match expected", expected.length, footer.length);
    }
}
