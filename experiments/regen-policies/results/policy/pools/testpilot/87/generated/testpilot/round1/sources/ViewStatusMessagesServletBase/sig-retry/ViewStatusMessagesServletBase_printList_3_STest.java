package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.util.Collections;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ViewStatusMessagesServletBase_printList_3_STest {

    @Test
    public void testPrintList() {
        // ----- arrange -------------------------------------------------------
        // mock a single Status instance
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(Status.ERROR);          // level
        when(status.getMessage()).thenReturn("Test message");    // message
        when(status.getOrigin()).thenReturn("origin");           // origin
        when(status.getDate()).thenReturn(0L);                   // epoch timestamp
        when(status.getThrowable()).thenReturn(null);            // no throwable

        // mock the StatusManager to return a list containing the mocked status
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));

        // concrete (anonymous) subclass of the abstract servlet base
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            public String getServletInfo() {
                return "test servlet";
            }

            // the abstract method introduced in newer Logback versions
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "Test Page Title";
            }

            // some Logback releases also declare this abstract method
            @Override
            public String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                return "Test Page Header";
            }
        };

        StringBuilder buf = new StringBuilder();

        // ----- act -----------------------------------------------------------
        servlet.printList(buf, sm);
        String output = buf.toString();

        // ----- assert --------------------------------------------------------
        // the formatted output must contain the message, origin and level
        assertThat(output, Matchers.containsString("Test message"));
        assertThat(output, Matchers.containsString("origin"));
        assertThat(output, Matchers.containsString("ERROR"));

        // each entry ends with a line separator
        assertTrue(output.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
