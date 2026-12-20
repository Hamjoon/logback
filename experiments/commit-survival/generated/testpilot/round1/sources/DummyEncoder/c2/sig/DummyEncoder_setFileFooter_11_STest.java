package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DummyEncoder#setFileFooter(String)}.
 */
public class DummyEncoder_setFileFooter_11_STest {

    @Test
    public void testSetFileFooter() {
        DummyEncoder encoder = new DummyEncoder();

        // initially the footer should be null
        assertNull(getFileFooter(encoder));

        // set a non‑null footer and verify
        String footer = "MyFooter";
        encoder.setFileFooter(footer);
        assertEquals(footer, getFileFooter(encoder));

        // set the footer to null and verify again
        encoder.setFileFooter(null);
        assertNull(getFileFooter(encoder));
    }

    /**
     * Retrieves the value of the private {@code fileFooter} field from a {@link DummyEncoder}
     * instance using reflection.
     *
     * @param encoder the encoder instance
     * @return the current file footer (may be {@code null})
     */
    private static String getFileFooter(DummyEncoder encoder) {
        try {
            Field field = DummyEncoder.class.getDeclaredField("fileFooter");
            field.setAccessible(true);
            return (String) field.get(encoder);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access DummyEncoder.fileFooter via reflection: " + e);
            return null; // unreachable – fail() throws AssertionError
        }
    }
}
