package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutBase#getFileFooter()}.
 */
public class LayoutBase_getFileFooter_9_STest {

    /**
     * Verifies that {@code getFileFooter()} returns {@code null} by default,
     * returns the value set via {@code setFileFooter(String)} and reflects
     * subsequent changes.
     */
    @Test
    public void testGetFileFooter() {
        // LayoutBase is abstract, so we create a minimal concrete subclass.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not used in this test
            }
        };

        // Default state – no footer has been set.
        assertNull("File footer should be null before any call to setFileFooter()", layout.getFileFooter());

        // Set a footer and verify it is returned.
        String footer1 = "MyFooter";
        layout.setFileFooter(footer1);
        assertEquals("File footer should match the value set", footer1, layout.getFileFooter());

        // Change the footer to a different value.
        String footer2 = "AnotherFooter";
        layout.setFileFooter(footer2);
        assertEquals("File footer should reflect the most recent value set", footer2, layout.getFileFooter());

        // Reset the footer to null and verify.
        layout.setFileFooter(null);
        assertNull("File footer should be null after being reset to null", layout.getFileFooter());
    }
}
