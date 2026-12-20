package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link HTMLLayoutBase#getPresentationHeader()} method.
 */
public class HTMLLayoutBase_getPresentationHeader_11_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Create a minimal concrete subclass of HTMLLayoutBase that supplies a header row
        // and a trivial default converter map.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void buildHeaderRowForTable(StringBuilder sbuf) {
                // Simple deterministic header row for verification.
                sbuf.append("<tr><th>col1</th><th>col2</th></tr>");
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No custom converters needed for this test.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Verify the overall structure.
        String ls = CoreConstants.LINE_SEPARATOR;
        assertThat(header, Matchers.allOf(
                // starts with <hr/> and a line separator
                Matchers.startsWith("<hr/>" + ls),

                // contains the log‑session start time paragraph (date is dynamic)
                Matchers.containsString("<p>Log session start time "),

                // contains the empty paragraph and the opening table tag
                Matchers.containsString("</p><p></p>" + ls + ls + "<table cellspacing=\"0\">"),

                // contains the custom header row we supplied
                Matchers.containsString("<tr><th>col1</th><th>col2</th></tr>")
        ));

        // Additional sanity check: the header should end with a line separator after the table opening tag.
        assertTrue("Header should end with a line separator after the opening <table> tag",
                header.endsWith(ls));
    }
}
