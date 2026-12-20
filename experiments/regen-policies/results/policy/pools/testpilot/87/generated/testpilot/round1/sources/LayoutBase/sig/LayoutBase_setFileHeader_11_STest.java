package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_STest {

    @Test
    public void testSetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Verify that a non‑null header is stored and returned correctly
        String header = "My file header\nLine2";
        layout.setFileHeader(header);
        assertEquals("Header should be stored unchanged", header, layout.getFileHeader());

        // Verify that setting the header to null clears the stored value
        layout.setFileHeader(null);
        assertNull("Header should be cleared when set to null", layout.getFileHeader());
    }
}
