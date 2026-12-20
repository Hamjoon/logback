/* --------------------------------------------------------------
   Fixed test class
   -------------------------------------------------------------- */
package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code service(HttpServletRequest, HttpServletResponse)} method of
 * {@link ViewStatusMessagesServletBase}. The test creates a concrete subclass,
 * injects a mocked {@code StatusManager} that returns a single {@code Status}
 * instance and verifies that the servlet writes an HTML page containing the
 * correctly formatted date and the escaped message.
 */
public class ViewStatusMessagesServletBase_service_1_STest {

    @Test
    public void testService() throws ServletException, IOException {
        // ----- arrange -------------------------------------------------------
        // Mock a Status object with a known date and a message that needs escaping.
        Status mockStatus = Mockito.mock(Status.class);
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00.000 UTC
        Mockito.when(mockStatus.getDate()).thenReturn(epoch.getTime()); // getDate() returns long
        Mockito.when(mockStatus.getMessage()).thenReturn("<test>");

        // Mock the StatusManager to return a list containing the mock status.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        List<Status> statusList = Collections.singletonList(mockStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create a concrete servlet that injects the mocked StatusManager.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            {
                // The field name in the original class is "statusManager".
                try {
                    java.lang.reflect.Field f = ViewStatusMessagesServletBase.class
                            .getDeclaredField("statusManager");
                    f.setAccessible(true);
                    f.set(this, mockStatusManager);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            }

            // The abstract methods of ViewStatusMessagesServletBase must be implemented.
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "Test Page";
            }

            @Override
            public String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                return "<h1>Header</h1>";
            }

            @Override
            public String getPageFooter(HttpServletRequest request, HttpServletResponse response) {
                return "<footer>Footer</footer>";
            }
        };

        // Mock request/response objects.
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        Mockito.when(response.getWriter()).thenReturn(writer);

        // ----- act -----------------------------------------------------------
        servlet.service(request, response);
        writer.flush(); // ensure all data is written to the StringWriter

        // ----- assert --------------------------------------------------------
        String output = stringWriter.toString();

        // The date should be formatted using the default pattern of CachingDateFormatter.
        CachingDateFormatter formatter = new CachingDateFormatter(
                CoreConstants.PATTERN_FOR_DATE_AND_TIME);
        String expectedDate = formatter.format(epoch.getTime());
        assertTrue("Output should contain the formatted date", output.contains(expectedDate));

        // The message must be HTML‑escaped.
        String escapedMessage = Transform.escapeTags("<test>");
        assertTrue("Output should contain the escaped message", output.contains(escapedMessage));

        // Basic HTML structure sanity check.
        assertTrue("Output should start with <html>", output.trim().toLowerCase().startsWith("<html"));
        assertTrue("Output should end with </html>", output.trim().toLowerCase().endsWith("</html>"));
    }
}
