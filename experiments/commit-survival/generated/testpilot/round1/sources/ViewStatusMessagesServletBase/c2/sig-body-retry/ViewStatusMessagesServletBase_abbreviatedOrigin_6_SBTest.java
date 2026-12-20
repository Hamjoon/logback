package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ViewStatusMessagesServletBase#abbreviatedOrigin(ch.qos.logback.core.status.Status)}.
 */
public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_SBTest {

    /**
     * Verifies that {@code abbreviatedOrigin} returns {@code null} when the status origin is {@code null},
     * and that it correctly extracts the simple class name from a fully‑qualified class name.
     */
    @Test
    public void testAbbreviatedOrigin() {
        // Create a concrete instance of the abstract base class (no behaviour needed for this test)
        ViewStatusMessagesServletBase servletBase = new ViewStatusMessagesServletBase() {
            // No additional implementation required
        };

        // --------------------------------------------------------------------
        // 1. Origin is null → method should return null
        // --------------------------------------------------------------------
        Status statusWithNullOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithNullOrigin.getOrigin()).thenReturn(null);
        assertNull("abbreviatedOrigin should return null when origin is null",
                servletBase.abbreviatedOrigin(statusWithNullOrigin));

        // --------------------------------------------------------------------
        // 2. Origin is an object whose class has a package → simple name is returned
        // --------------------------------------------------------------------
        Status statusWithArrayListOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithArrayListOrigin.getOrigin()).thenReturn(new java.util.ArrayList<>());
        String result = servletBase.abbreviatedOrigin(statusWithArrayListOrigin);
        assertEquals("ArrayList", result);
    }
}
