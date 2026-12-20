package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_STest {

    @Test
    public void testGetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // 1. By default the file footer should be null
        assertNull("Default fileFooter should be null", layout.getFileFooter());

        // 2. After setting a non‑null footer, getFileFooter should return it
        String footer = "MyFooter";
        layout.setFileFooter(footer);
        assertEquals("FileFooter should return the value that was set", footer, layout.getFileFooter());

        // 3. Setting the footer back to null should make getFileFooter return null again
        layout.setFileFooter(null);
        assertNull("FileFooter should be null after setting it to null", layout.getFileFooter());
    }
}
