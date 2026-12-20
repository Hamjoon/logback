package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] footer = encoder.footerBytes();

        // Assert
        assertNotNull("footerBytes() must not return null", footer);
        byte[] expected = "footer".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("footerBytes() should return the expected byte sequence", expected, footer);
    }
}
