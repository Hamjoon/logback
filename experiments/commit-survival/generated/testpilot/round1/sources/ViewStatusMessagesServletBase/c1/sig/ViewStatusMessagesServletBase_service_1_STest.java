package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;

/**
 * Tests the {@link ViewStatusMessagesServletBase#service(HttpServletRequest, HttpServletResponse)} method.
 */
public class ViewStatusMessagesServletBase_service_1_STest {

    @Test
    public void testService() throws ServletException, IOException {
        // ------------------------------------------------------------
        // Arrange – mock servlet request/response and a simple status list
        // ------------------------------------------------------------
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);

        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Mockito.when(response.getWriter()).thenReturn(printWriter);

        // Create a tiny status list containing a single error message
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        List<Status> statusList = new ArrayList<>();
        statusList.add(new StatusBase(Status.ERROR, "Test message", this));
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ------------------------------------------------------------
        // Act – invoke the service method on a concrete subclass
        // ------------------------------------------------------------
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                return statusManager;
            }

            @Override
            protected String getTitle() {
                return "Test Title";
            }
        };

        servlet.service(request, response);
        printWriter.flush();

        // ------------------------------------------------------------
        // Assert – verify that the generated HTML contains expected data
        // ------------------------------------------------------------
        String output = stringWriter.toString();

        // The servlet should set the content type to HTML with UTF‑8 charset
        Mockito.verify(response).setContentType("text/html;charset=UTF-8");

        // The page title must be present
        assertThat(output, Matchers.containsString("<title>Test Title</title>"));

        // The status message must be HTML‑escaped and therefore present verbatim
        assertThat(output, Matchers.containsString("Test message"));
    }
}
