package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EchoEncoder_footerBytes_2_SBTest {

    @Test
    public void testFooterBytes() {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // When no footer is set, footerBytes() should return null
        assertNull("footerBytes() should return null when fileFooter is not set", encoder.footerBytes());

        // Set a footer string
        String footer = "myFooter";
        encoder.setFileFooter(footer);

        // Expected byte array using the same conversion as EchoEncoder (platform default charset)
        byte[] expected = footer.getBytes();

        // Verify that footerBytes() returns the correct byte array
        assertArrayEquals("footerBytes() should return the bytes of the set footer", expected, encoder.footerBytes());
    }
}
