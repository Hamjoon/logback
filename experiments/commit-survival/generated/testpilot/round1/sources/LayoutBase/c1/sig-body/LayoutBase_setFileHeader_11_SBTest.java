package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_SBTest {

    @Test
    public void testSetFileHeader() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not needed for this test
                return null;
            }
        };

        // Verify that a non‑null header is stored correctly
        String header = "MyFileHeader";
        layout.setFileHeader(header);
        assertEquals("The fileHeader should match the value set via setFileHeader()", header, layout.getFileHeader());

        // Verify that setting the header to null clears the stored value
        layout.setFileHeader(null);
        assertNull("The fileHeader should be null after setting a null value", layout.getFileHeader());
    }
}
