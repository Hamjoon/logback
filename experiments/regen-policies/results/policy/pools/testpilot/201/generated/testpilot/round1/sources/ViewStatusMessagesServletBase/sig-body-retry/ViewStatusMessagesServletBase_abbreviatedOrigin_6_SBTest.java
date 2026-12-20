package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#abbreviatedOrigin(Status)}.
 */
public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link ViewStatusMessagesServletBase}
     * that supplies the abstract methods required for instantiation.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        @Override
        protected ch.qos.logback.core.status.StatusManager getStatusManager() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected String getPageTitle(HttpServletRequest request,
                                      HttpServletResponse response) {
            // Not needed for this test.
            return null;
        }
    }

    /**
     * Verifies that {@code abbreviatedOrigin} returns the simple class name of the
     * origin object, returns {@code null} when the origin is {@code null}, and
     * correctly handles class names that contain package separators.
     */
    @Test
    public void testAbbreviatedOrigin() {
        // Create a concrete instance of the abstract servlet base.
        ViewStatusMessagesServletBase servlet = new TestServlet();

        // --------------------------------------------------------------------
        // Case 1: origin is null → method should return null.
        // --------------------------------------------------------------------
        Status statusWithNullOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithNullOrigin.getOrigin()).thenReturn(null);
        assertNull("When origin is null the result must be null",
                servlet.abbreviatedOrigin(statusWithNullOrigin));

        // --------------------------------------------------------------------
        // Case 2: origin is an object whose class name contains a package.
        // Expected result is the simple class name (after the last dot).
        // --------------------------------------------------------------------
        Status statusWithArrayListOrigin = Mockito.mock(Status.class);
        Object arrayListOrigin = new java.util.ArrayList<>();
        Mockito.when(statusWithArrayListOrigin.getOrigin()).thenReturn(arrayListOrigin);
        String result = servlet.abbreviatedOrigin(statusWithArrayListOrigin);
        assertEquals("ArrayList", result);

        // --------------------------------------------------------------------
        // Case 3: origin is an object from a sub‑package (e.g., java.util.Map.Entry).
        // The method should still return the simple name "Entry".
        // --------------------------------------------------------------------
        Status statusWithEntryOrigin = Mockito.mock(Status.class);
        Object entryOrigin = java.util.Map.entry("key", "value"); // JDK 9+ factory method
        Mockito.when(statusWithEntryOrigin.getOrigin()).thenReturn(entryOrigin);
        String entryResult = servlet.abbreviatedOrigin(statusWithEntryOrigin);
        // The concrete class may be something like SimpleImmutableEntry,
        // but its simple name ends with "Entry".
        assertTrue("Result should end with 'Entry'", entryResult.endsWith("Entry"));
    }
}
