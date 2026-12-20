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
        // Create an EchoEncoder instance (raw type to avoid generic boilerplate)
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // 1. When no footer is set, footerBytes() should return null
        assertNull("footerBytes() should return null when fileFooter is not set", encoder.footerBytes());

        // 2. When a footer is set, footerBytes() should return its byte representation
        String expectedFooter = "TestFooterString";
        encoder.setFileFooter(expectedFooter);
        byte[] actualBytes = encoder.footerBytes();

        assertNotNull("footerBytes() should not be null after setting a footer", actualBytes);
        assertArrayEquals("footerBytes() should return the exact bytes of the footer string",
                expectedFooter.getBytes(), actualBytes);
    }
}
