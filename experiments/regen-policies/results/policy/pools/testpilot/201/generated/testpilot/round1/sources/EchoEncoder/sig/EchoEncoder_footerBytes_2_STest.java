package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_footerBytes_2_STest {

    @Test
    public void testFooterBytes() {
        // Arrange: create a fresh EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // Act: retrieve the footer bytes
        byte[] footer = encoder.footerBytes();

        // Assert: EchoEncoder does not define a footer, so the result should be null
        assertNull("EchoEncoder.footerBytes() should return null", footer);
    }
}
