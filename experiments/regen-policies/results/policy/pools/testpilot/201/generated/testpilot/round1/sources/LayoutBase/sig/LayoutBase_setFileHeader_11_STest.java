package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_STest {

    @Test
    public void testSetFileHeader() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Verify default header is null
        assertNull(layout.getFileHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "MyFileHeader";
        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader());

        // Set the header to null and verify it clears the stored value
        layout.setFileHeader(null);
        assertNull(layout.getFileHeader());
    }
}
