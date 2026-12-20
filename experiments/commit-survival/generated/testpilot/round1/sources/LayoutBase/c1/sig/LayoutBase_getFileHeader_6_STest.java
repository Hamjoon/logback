package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileHeader_6_STest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the file header should be null
        assertNull("Default file header should be null", layout.getFileHeader());

        // Set a file header and verify it is returned correctly
        String header1 = "Header line 1";
        layout.setFileHeader(header1);
        assertEquals("File header should match the value set", header1, layout.getFileHeader());

        // Change the file header to a different value and verify again
        String header2 = "Another header";
        layout.setFileHeader(header2);
        assertEquals("File header should reflect the most recent value set", header2, layout.getFileHeader());

        // Setting the header to null should reset it to null
        layout.setFileHeader(null);
        assertNull("File header should be null after being set to null", layout.getFileHeader());
    }
}
