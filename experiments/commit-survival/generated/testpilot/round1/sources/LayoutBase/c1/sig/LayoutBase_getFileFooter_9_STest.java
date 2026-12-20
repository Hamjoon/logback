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
                // Not relevant for this test
                return null;
            }
        };

        // By default the file footer should be null
        assertNull("File footer should be null before it is set", layout.getFileFooter());

        // Set a file footer and verify that the getter returns the same value
        String expectedFooter = "MyFileFooter";
        layout.setFileFooter(expectedFooter);
        assertEquals("File footer should match the value that was set", expectedFooter, layout.getFileFooter());
    }
}
