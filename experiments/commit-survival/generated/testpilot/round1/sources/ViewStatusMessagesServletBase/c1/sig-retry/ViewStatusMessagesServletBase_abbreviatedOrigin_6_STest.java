package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    @Test
    public void testAbbreviatedOrigin() {
        // Create a concrete instance of the abstract servlet base.
        // Only the abstract methods required for compilation are overridden.
        ViewStatusMessagesServletBase servletBase = new ViewStatusMessagesServletBase() {
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Not needed for this test
                return "";
            }

            @Override
            protected String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                // Not needed for this test
                return "";
            }

            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test
                return null;
            }
        };

        // 1. Normal origin – should be abbreviated (e.g., org.example.MyClass -> o.e.MyClass)
        Status statusWithOrigin = new InfoStatus("some message", "org.example.MyClass");
        String abbreviated = servletBase.abbreviatedOrigin(statusWithOrigin);
        assertEquals("o.e.MyClass", abbreviated);

        // 2. Null origin – should return empty string
        Status statusNullOrigin = new InfoStatus("some message", null);
        String resultNullOrigin = servletBase.abbreviatedOrigin(statusNullOrigin);
        assertEquals("", resultNullOrigin);

        // 3. Null status – should also return empty string
        String resultNullStatus = servletBase.abbreviatedOrigin(null);
        assertEquals("", resultNullStatus);
    }
}
