package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileHeader_6_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not needed for this test
                return null;
            }
        };

        // By default the file header should be null
        assertNull("File header should be null before being set", layout.getFileHeader());

        // Set a file header and verify that the getter returns the same value
        String expectedHeader = "MyFileHeader";
        layout.setFileHeader(expectedHeader);
        assertEquals("File header should match the value that was set", expectedHeader, layout.getFileHeader());
    }
}
