package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileHeader_6_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify the default value is null
        assertNull("The default fileHeader should be null", layout.getFileHeader());

        // Set a file header and verify the getter returns the same value
        String expectedHeader = "MyFileHeader";
        layout.setFileHeader(expectedHeader);
        assertEquals("getFileHeader() should return the value set via setFileHeader()", 
                     expectedHeader, layout.getFileHeader());
    }
}
