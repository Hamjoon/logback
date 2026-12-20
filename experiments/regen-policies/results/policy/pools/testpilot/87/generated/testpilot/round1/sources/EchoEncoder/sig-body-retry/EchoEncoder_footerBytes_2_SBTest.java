package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EchoEncoder_footerBytes_2_SBTest {

    /**
     * Helper that uses reflection to set the private {@code fileFooter} field of {@link EchoEncoder}.
     *
     * @param encoder the encoder instance
     * @param footer  the footer value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private void setFileFooter(EchoEncoder<?> encoder, String footer) throws Exception {
        Field footerField = EchoEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        footerField.set(encoder, footer);
    }

    @Test
    public void testFooterBytes() throws Exception {
        EchoEncoder<?> encoder = new EchoEncoder<>();

        // Case 1: fileFooter is null -> footerBytes() should return null
        setFileFooter(encoder, null);
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());

        // Case 2: fileFooter is set -> footerBytes() should return its byte representation
        String footer = "TestFooter" + CoreConstants.LINE_SEPARATOR;
        setFileFooter(encoder, footer);
        byte[] expected = footer.getBytes();
        assertArrayEquals("footerBytes() should return the bytes of the configured footer",
                expected, encoder.footerBytes());
    }
}
