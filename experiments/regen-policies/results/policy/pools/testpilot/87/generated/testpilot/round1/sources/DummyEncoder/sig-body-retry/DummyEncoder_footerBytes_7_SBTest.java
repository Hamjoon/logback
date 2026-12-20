package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        DummyEncoder encoder = new DummyEncoder();

        // When no footer is set, footerBytes() should return null
        assertNull("footerBytes() must return null when fileFooter is null", encoder.footerBytes());

        // Set a non‑null footer and verify the returned byte array matches the UTF‑8 encoding
        String footer = "TestFooter";
        encoder.setFileFooter(footer);
        byte[] expected = footer.getBytes(StandardCharsets.UTF_8);
        byte[] actual = encoder.footerBytes();

        assertNotNull("footerBytes() must not return null after setting a footer", actual);
        assertArrayEquals("footerBytes() must return the UTF‑8 encoded footer string", expected, actual);

        // Setting an empty footer should yield an empty byte array (not null)
        encoder.setFileFooter("");
        byte[] emptyResult = encoder.footerBytes();
        assertNotNull("footerBytes() must not return null for empty footer", emptyResult);
        assertEquals("footerBytes() must return an empty array for empty footer", 0, emptyResult.length);
    }
}
