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

        // 1. By default the file header should be null
        assertNull("File header should be null before it is set", layout.getFileHeader());

        // 2. Set a file header and verify the getter returns the same value
        String expectedHeader = "Header line 1\nHeader line 2";
        layout.setFileHeader(expectedHeader);
        assertEquals("File header should match the value that was set", expectedHeader, layout.getFileHeader());

        // 3. Ensure the stored header is not affected by later changes to the original string reference
        // (Strings are immutable, but this also confirms the getter returns the stored reference)
        String differentHeader = expectedHeader + " extra";
        assertEquals("File header should remain unchanged after external string manipulation",
                expectedHeader, layout.getFileHeader());
    }
}
