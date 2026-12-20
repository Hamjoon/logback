package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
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
        assertNotNull("footerBytes() should not return null", footer);
        // The DummyEncoder is expected to return the literal string "footer" as its footer.
        byte[] expected = "footer".getBytes();
        assertArrayEquals("footerBytes() should return the bytes of the string \"footer\"",
                expected, footer);
    }
}
