package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code abbreviatedOrigin} helper method of {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    /**
     * Minimal concrete subclass that supplies the abstract {@code getPageTitle}
     * method and exposes the protected {@code abbreviatedOrigin} method for testing.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        @Override
        protected String getPageTitle(HttpServletRequest request,
                                      HttpServletResponse response) {
            // The title is irrelevant for this test.
            return "test";
        }

        /** Exposes the protected method so the test can call it directly. */
        String callAbbreviatedOrigin(Status s) {
            return abbreviatedOrigin(s);
        }
    }

    @Test
    public void testAbbreviatedOrigin() {
        TestServlet servlet = new TestServlet();

        // 1. origin is null -> should return empty string
        Status nullOrigin = new InfoStatus("msg", null);
        assertEquals(CoreConstants.EMPTY_STRING, servlet.callAbbreviatedOrigin(nullOrigin));

        // 2. origin contains a package -> should return simple class name
        Status withPackage = new InfoStatus("msg", "com.example.MyClass");
        assertEquals("MyClass", servlet.callAbbreviatedOrigin(withPackage));

        // 3. origin has no package separator -> should return the original string unchanged
        Status noPackage = new InfoStatus("msg", "MyClassOnly");
        assertEquals("MyClassOnly", servlet.callAbbreviatedOrigin(noPackage));
    }
}
