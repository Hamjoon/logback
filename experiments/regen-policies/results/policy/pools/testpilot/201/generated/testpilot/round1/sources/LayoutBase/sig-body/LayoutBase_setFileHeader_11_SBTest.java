package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_SBTest {

    @Test
    public void testSetFileHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Minimal implementation; not used in this test
                return null;
            }
        };

        // Verify that a non‑null header is stored correctly
        String header = "MyFileHeader\nLine2";
        layout.setFileHeader(header);
        assertEquals("The fileHeader should match the value set", header, layout.getFileHeader());

        // Verify that setting a null header clears the stored value
        layout.setFileHeader(null);
        assertNull("The fileHeader should be null after setting null", layout.getFileHeader());
    }
}
