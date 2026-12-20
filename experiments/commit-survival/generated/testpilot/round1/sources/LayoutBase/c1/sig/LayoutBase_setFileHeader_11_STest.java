package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_STest {

    @Test
    public void testSetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Initially the file header should be null
        assertNull("File header should be null before setting", layout.getFileHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "My file header\nSecond line";
        layout.setFileHeader(header);
        assertEquals("File header should match the value that was set", header, layout.getFileHeader());

        // Set the header to null and verify the field is cleared
        layout.setFileHeader(null);
        assertNull("File header should be null after setting to null", layout.getFileHeader());
    }
}
