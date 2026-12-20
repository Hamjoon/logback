package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ViewStatusMessagesServletBase_printHeader_4_STest {

    @Test
    public void testPrintHeader() {
        // Create a minimal concrete instance of the abstract servlet base.
        // Only the abstract getPageTitle method has to be implemented for the test.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "Test Title";
            }
        };

        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String html = buf.toString();

        // Basic structural checks – the header must contain the expected HTML fragments
        assertThat(html, containsString("<!DOCTYPE html"));
        assertThat(html, containsString("<html"));
        assertThat(html, containsString("<head"));
        assertThat(html, containsString("<title"));
        assertThat(html, containsString("</head>"));
        assertThat(html, containsString("<body"));
        assertThat(html, containsString("</body>"));

        // Verify that the implementation uses the standard line separator defined by Logback
        assertThat(html, containsString(CoreConstants.LINE_SEPARATOR));
    }
}
