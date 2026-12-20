package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class ViewStatusMessagesServletBase_printList_3_STest {

    @Test
    public void testPrintList() {
        // ----- arrange -------------------------------------------------------
        // mock a Status object
        Status mockStatus = Mockito.mock(Status.class);
        long fixedTimestamp = 0L;                     // epoch start
        Mockito.when(mockStatus.getTimestamp()).thenReturn(fixedTimestamp);
        Mockito.when(mockStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(mockStatus.getMessage()).thenReturn("<msg>");
        RuntimeException ex = new RuntimeException("boom");
        Mockito.when(mockStatus.getThrowable()).thenReturn(ex);

        // mock a StatusManager that returns a list containing the mock status
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        List<Status> statusList = Collections.singletonList(mockStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // concrete (anonymous) instance of the abstract servlet base
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager(HttpServletRequest request) {
                // not used in this test
                return null;
            }

            @Override
            protected String getPageTitle(HttpServletRequest request,
                                          HttpServletResponse response) {
                return "Test Page";
            }
        };

        StringBuilder buf = new StringBuilder();

        // ----- act -----------------------------------------------------------
        servlet.printList(buf, mockManager);

        // ----- assert --------------------------------------------------------
        String output = buf.toString();

        // expected timestamp formatted by the same utility used in the code
        String expectedTimestamp = new CachingDateFormatter().format(fixedTimestamp);
        // message should be HTML‑escaped
        String expectedEscapedMessage = Transform.escapeTags("<msg>");

        // verify that the output contains the formatted timestamp
        assertThat(output, containsString(expectedTimestamp));
        // verify that the escaped message appears
        assertThat(output, containsString(expectedEscapedMessage));
        // verify that the stack trace of the throwable is rendered
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
        // verify that a line separator is present (the method appends one after each entry)
        assertThat(output, containsString(CoreConstants.LINE_SEPARATOR));
    }
}
