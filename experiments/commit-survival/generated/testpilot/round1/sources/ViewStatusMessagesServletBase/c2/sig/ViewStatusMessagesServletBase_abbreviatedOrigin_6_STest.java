package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    // Simple concrete subclass to expose the protected method
    private static class TestServlet extends ViewStatusMessagesServletBase {
        String callAbbreviatedOrigin(Status s) {
            return abbreviatedOrigin(s);
        }
    }

    @Test
    public void testAbbreviatedOrigin() {
        TestServlet servlet = new TestServlet();

        // 1. origin is null -> should return empty string
        Status nullOrigin = new Status(Status.Level.INFO, null, "msg", null);
        assertEquals(CoreConstants.EMPTY_STRING, servlet.callAbbreviatedOrigin(nullOrigin));

        // 2. origin contains a package -> should return simple class name
        Status withPackage = new Status(Status.Level.INFO, "com.example.MyClass", "msg", null);
        assertEquals("MyClass", servlet.callAbbreviatedOrigin(withPackage));

        // 3. origin has no package separator -> should return the original string unchanged
        Status noPackage = new Status(Status.Level.INFO, "MyClassOnly", "msg", null);
        assertEquals("MyClassOnly", servlet.callAbbreviatedOrigin(noPackage));
    }
}
