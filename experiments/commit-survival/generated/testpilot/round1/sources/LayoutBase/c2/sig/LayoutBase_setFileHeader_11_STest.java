package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_STest {

    @Test
    public void testSetFileHeader() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout needed for this test
                return null;
            }
        };

        // Initially the file header should be null
        assertNull("File header should be null before setting", layout.getFileHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "MyFileHeader";
        layout.setFileHeader(header);
        assertEquals("File header should match the value set", header, layout.getFileHeader());

        // Setting the header to null should clear it
        layout.setFileHeader(null);
        assertNull("File header should be null after setting to null", layout.getFileHeader());
    }
}
