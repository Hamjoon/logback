package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.junit.Assert.*;

public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_STest {

    @Test
    public void testAbbreviatedOrigin() {
        // Create a concrete instance of the abstract base class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test
                return null;
            }

            // The abstract method that must be implemented for instantiation.
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Simple stub implementation – not used in this test.
                return CoreConstants.EMPTY_STRING;
            }
        };

        // ---- Scenario 1: fully‑qualified class name ----
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getOrigin()).thenReturn("com.example.project.MyClass");
        String result1 = servlet.abbreviatedOrigin(status1);
        assertEquals("MyClass", result1);

        // ---- Scenario 2: null origin ----
        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getOrigin()).thenReturn(null);
        String result2 = servlet.abbreviatedOrigin(status2);
        assertEquals(CoreConstants.EMPTY_STRING, result2);
    }
}
