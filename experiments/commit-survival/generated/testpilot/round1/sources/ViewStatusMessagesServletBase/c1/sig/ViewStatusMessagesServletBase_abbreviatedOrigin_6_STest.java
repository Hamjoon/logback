package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    @Test
    public void testAbbreviatedOrigin() {
        // Create a concrete instance of the abstract servlet base
        ViewStatusMessagesServletBase servletBase = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test
                return null;
            }
        };

        // 1. Normal origin – should be abbreviated (e.g., org.example.MyClass -> o.e.MyClass)
        Status statusWithOrigin = new Status(Status.INFO, "org.example.MyClass", "some message");
        String abbreviated = servletBase.abbreviatedOrigin(statusWithOrigin);
        assertEquals("o.e.MyClass", abbreviated);

        // 2. Null origin – should return empty string
        Status statusNullOrigin = new Status(Status.INFO, null, "some message");
        String resultNullOrigin = servletBase.abbreviatedOrigin(statusNullOrigin);
        assertEquals("", resultNullOrigin);

        // 3. Null status – should also return empty string
        String resultNullStatus = servletBase.abbreviatedOrigin(null);
        assertEquals("", resultNullStatus);
    }
}
