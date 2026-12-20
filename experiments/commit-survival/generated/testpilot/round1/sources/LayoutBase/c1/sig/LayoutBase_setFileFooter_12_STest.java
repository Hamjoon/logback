package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileFooter_12_STest {

    @Test
    public void testSetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // Initially the footer should be null
        assertNull(layout.getFileFooter());

        // Set a non‑null footer and verify it is stored correctly
        String footer = "Footer line 1\nFooter line 2";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());

        // Setting the footer to null should clear the stored value
        layout.setFileFooter(null);
        assertNull(layout.getFileFooter());
    }
}
