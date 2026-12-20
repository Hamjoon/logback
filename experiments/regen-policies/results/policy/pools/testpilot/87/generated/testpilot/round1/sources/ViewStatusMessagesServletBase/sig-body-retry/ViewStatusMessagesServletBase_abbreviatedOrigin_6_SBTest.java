package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#abbreviatedOrigin(Status)}.
 */
public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_SBTest {

    // Minimal concrete subclass so we can instantiate the abstract base class.
    private static class DummyServlet extends ViewStatusMessagesServletBase {

        @Override
        protected StatusManager getStatusManager() {
            return null; // not needed for this test
        }

        // The abstract methods required by ViewStatusMessagesServletBase.
        @Override
        protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
            return null;
        }

        @Override
        protected String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
            return null;
        }
    }

    // Simple class used as an origin to verify the normal (dot‑present) path.
    private static class MyOrigin {
        // no content needed
    }

    @Test
    public void testAbbreviatedOrigin() {
        DummyServlet servlet = new DummyServlet();

        // 1. Origin is null → method should return null.
        Status statusWithNullOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithNullOrigin.getOrigin()).thenReturn(null);
        assertNull("When origin is null the result must be null",
                servlet.abbreviatedOrigin(statusWithNullOrigin));

        // 2. Origin is a standard JDK class (java.lang.String) → expect simple class name.
        Status statusWithStringOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithStringOrigin.getOrigin()).thenReturn("a string");
        assertEquals("String", servlet.abbreviatedOrigin(statusWithStringOrigin));

        // 3. Origin is a user‑defined class → expect its simple name.
        Status statusWithMyOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithMyOrigin.getOrigin()).thenReturn(new MyOrigin());
        assertEquals("MyOrigin", servlet.abbreviatedOrigin(statusWithMyOrigin));
    }
}
