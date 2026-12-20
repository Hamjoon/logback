package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileHeader_11_SBTest {

    // Minimal concrete implementation of the abstract LayoutBase class
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout needed for this test
            return null;
        }
    }

    @Test
    public void testSetFileHeader() {
        TestLayout layout = new TestLayout();

        // Initially the header should be null
        assertNull("Header should be null before setting", layout.getFileHeader());

        // Set a non‑null header and verify
        String header = "MyHeader";
        layout.setFileHeader(header);
        assertEquals("Header should match the value set", header, layout.getFileHeader());

        // Change the header to a different value and verify
        String newHeader = "AnotherHeader";
        layout.setFileHeader(newHeader);
        assertEquals("Header should be updated to the new value", newHeader, layout.getFileHeader());

        // Set the header to null and verify it is cleared
        layout.setFileHeader(null);
        assertNull("Header should be null after setting to null", layout.getFileHeader());
    }
}
