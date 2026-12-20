package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class EchoEncoder_footerBytes_2_SBTest {

    @Test
    public void testFooterBytes() throws Exception {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // When no footer is set, footerBytes() should return null
        assertNull("footerBytes() should return null when fileFooter is not set", encoder.footerBytes());

        // Set a footer string via reflection (setFileFooter may not be public in this version)
        String footer = "myFooter";
        Field footerField = EchoEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        footerField.set(encoder, footer);

        // Expected byte array using the same conversion as EchoEncoder (platform default charset)
        byte[] expected = footer.getBytes();

        // Verify that footerBytes() returns the correct byte array
        assertArrayEquals("footerBytes() should return the bytes of the set footer", expected, encoder.footerBytes());
    }
}
