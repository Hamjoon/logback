package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getFileFooter_9_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase using an anonymous class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Dummy implementation – not used in this test
                return null;
            }
        };

        // Define the expected footer and set it on the layout
        String expectedFooter = "TestFooter123";
        layout.setFileFooter(expectedFooter);

        // Verify that getFileFooter returns the value that was set
        assertEquals("The file footer should match the value set via setFileFooter()", 
                     expectedFooter, layout.getFileFooter());
    }
}
