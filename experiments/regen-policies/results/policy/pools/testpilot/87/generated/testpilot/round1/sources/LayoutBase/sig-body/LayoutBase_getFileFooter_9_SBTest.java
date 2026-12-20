package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // By default the footer should be null
        assertNull("File footer should be null before it is set", layout.getFileFooter());

        // Set a footer and verify that the getter returns the same value
        String expectedFooter = "MyFileFooter";
        layout.setFileFooter(expectedFooter);
        assertEquals("File footer should match the value set via setFileFooter",
                expectedFooter, layout.getFileFooter());

        // Reset to null and verify again
        layout.setFileFooter(null);
        assertNull("File footer should be null after being reset to null", layout.getFileFooter());
    }
}
