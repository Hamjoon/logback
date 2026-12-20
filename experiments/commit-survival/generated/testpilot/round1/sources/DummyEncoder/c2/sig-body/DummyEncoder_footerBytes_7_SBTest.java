package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class DummyEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() throws Exception {
        // Create encoder with default state (fileFooter == null)
        DummyEncoder encoder = new DummyEncoder();

        // When fileFooter is null the method must return null
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());

        // Set a non‑null footer using reflection (DummyEncoder does not expose a public setter)
        String footer = "FOOTER_TEXT";
        Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        footerField.set(encoder, footer);

        // Invoke the protected encodeString method from EncoderBase to obtain the expected byte array
        Method encodeStringMethod = EncoderBase.class.getDeclaredMethod("encodeString", String.class);
        encodeStringMethod.setAccessible(true);
        byte[] expected = (byte[]) encodeStringMethod.invoke(encoder, footer);

        // Now call footerBytes() and verify it returns the correctly encoded bytes
        byte[] actual = encoder.footerBytes();
        assertNotNull("footerBytes() should not return null when fileFooter is set", actual);
        assertArrayEquals("footerBytes() should return the encoded footer string", expected, actual);
    }
}
