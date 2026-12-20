package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        // The DummyEncoder (like other EncoderBase implementations) returns the configured
        // footer bytes. We need to set the footer before invoking footerBytes().
        byte[] expected = "footer".getBytes();
        encoder.setFooter(expected);

        // Act
        byte[] footer = encoder.footerBytes();

        // Assert
        assertNotNull("footerBytes() should not return null after a footer has been set", footer);
        assertArrayEquals(
                "footerBytes() should return the bytes of the string \"footer\"",
                expected,
                footer
        );
    }
}
