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
        EchoEncoder encoder = new EchoEncoder();

        // Case 1: fileFooter is null -> footerBytes() should return null
        encoder.setFileFooter(null);
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());

        // Case 2: fileFooter is set -> footerBytes() should return its byte representation
        String footer = "TestFooter" + CoreConstants.LINE_SEPARATOR;
        encoder.setFileFooter(footer);
        byte[] expected = footer.getBytes();
        assertArrayEquals("footerBytes() should return the bytes of the configured footer", expected, encoder.footerBytes());
    }
}
