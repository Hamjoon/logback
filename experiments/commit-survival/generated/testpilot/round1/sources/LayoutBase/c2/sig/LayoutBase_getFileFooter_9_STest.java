package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_STest {

    @Test
    public void testGetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // 1. By default the file footer should be null
        assertNull("Default fileFooter should be null", layout.getFileFooter());

        // 2. After setting a non‑null footer, getFileFooter must return the same value
        String expectedFooter = "MyTestFooter";
        layout.setFileFooter(expectedFooter);
        assertEquals("FileFooter should match the value that was set", expectedFooter, layout.getFileFooter());

        // 3. Setting the footer back to null should make getFileFooter return null again
        layout.setFileFooter(null);
        assertNull("FileFooter should be null after being set to null", layout.getFileFooter());
    }
}
