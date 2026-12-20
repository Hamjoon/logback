package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileHeader_6_STest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // 1. By default the file header should be null
        assertNull("File header should be null before any assignment", layout.getFileHeader());

        // 2. After setting a non‑null header, getFileHeader must return the same value
        String header = "=== Log File Header ===\n";
        layout.setFileHeader(header);
        assertEquals("File header should match the value that was set", header, layout.getFileHeader());

        // 3. Setting the header back to null should result in a null return value again
        layout.setFileHeader(null);
        assertNull("File header should be null after being reset to null", layout.getFileHeader());
    }
}
