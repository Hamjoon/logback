package ch.qos.logback.core.status;

import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link ViewStatusMessagesServletBase#service(HttpServletRequest, HttpServletResponse)} method.
 */
public class ViewStatusMessagesServletBase_service_1_STest {

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange ---------------------------------------------------------

        // a simple status message that we expect to appear in the servlet output
        final String expectedMessage = "Test status message";

        // mock StatusManager to return a list containing the above status
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Status testStatus = new InfoStatus(expectedMessage, this);
        List<Status> statusList = Collections.singletonList(testStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // create a concrete servlet that returns our mocked StatusManager
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                return mockStatusManager;
            }

            // the abstract method required by ViewStatusMessagesServletBase
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "Test Page";
            }
        };

        // mock request – no parameters are needed for this test
        HttpServletRequest mockRequest = Mockito.mock(HttpServletRequest.class);
        Mockito.when(mockRequest.getParameter(Mockito.anyString())).thenReturn(null);

        // capture the servlet's output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);
        Mockito.when(mockResponse.getWriter()).thenReturn(writer);

        // ----- act -------------------------------------------------------------

        servlet.service(mockRequest, mockResponse);
        writer.flush(); // ensure all data is written to the ByteArrayOutputStream

        String output = baos.toString(StandardCharsets.UTF_8.name());

        // ----- assert ----------------------------------------------------------

        // the servlet should set the content type to HTML with UTF‑8 charset
        Mockito.verify(mockResponse).setContentType("text/html;charset=UTF-8");

        // the output must contain the expected status message
        assertThat(output, containsString(expectedMessage));

        // the output should contain basic HTML structure (very lightweight check)
        assertThat(output, both(containsString("<html")).and(containsString("</html>")));

        // the output should contain the date formatter header (ensures the servlet executed its logic)
        assertThat(output, containsString(CachingDateFormatter.getDateFormatPattern()));
    }
}
