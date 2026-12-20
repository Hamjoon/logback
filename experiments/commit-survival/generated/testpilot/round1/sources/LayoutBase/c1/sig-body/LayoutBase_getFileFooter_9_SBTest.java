package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // 1. Verify the default value is null
        assertNull("Default fileFooter should be null", layout.getFileFooter());

        // 2. Set a footer and verify the getter returns the same value
        String expectedFooter = "MyFooter";
        layout.setFileFooter(expectedFooter);
        assertEquals("FileFooter should match the value set via setFileFooter",
                     expectedFooter, layout.getFileFooter());
    }
}
