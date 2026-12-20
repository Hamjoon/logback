package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileFooter_12_SBTest {

    @Test
    public void testSetFileFooter() {
        // Create an anonymous concrete subclass of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {};

        // Initially the footer should be null
        assertNull(layout.getFileFooter());

        // Set a footer and verify it is stored correctly
        String footer = "myFooter";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());

        // Overwrite the footer with a new value and verify the update
        String newFooter = "newFooter";
        layout.setFileFooter(newFooter);
        assertEquals(newFooter, layout.getFileFooter());
    }
}
