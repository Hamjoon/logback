package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getPresentationHeader()}.
 * The test creates a minimal concrete subclass of {@link HTMLLayoutBase}
 * that supplies a simple implementation of {@code buildHeaderRowForTable}
 * and a stub implementation of the required {@code getDefaultConverterMap()}
 * method. The produced header string is then verified for the expected static parts
 * while allowing the dynamic date portion to vary.
 */
public class HTMLLayoutBase_getPresentationHeader_11_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected void buildHeaderRowForTable(StringBuilder sbuf) {
                // Simple deterministic header row for verification.
                sbuf.append("<tr><th>col</th></tr>");
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // HTMLLayoutBase requires this abstract method; an empty map is sufficient for the test.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Verify the static prefix.
        String expectedPrefix = "<hr/>" + CoreConstants.LINE_SEPARATOR
                + "<p>Log session start time ";
        assertThat("Header should start with the expected prefix", header,
                Matchers.startsWith(expectedPrefix));

        // Verify the static middle part (date closing tag, empty paragraph, table start).
        String expectedMiddle = "</p><p></p>" + CoreConstants.LINE_SEPARATOR
                + CoreConstants.LINE_SEPARATOR
                + "<table cellspacing=\"0\">" + CoreConstants.LINE_SEPARATOR;
        assertThat("Header should contain the expected middle section", header,
                Matchers.containsString(expectedMiddle));

        // Verify that the custom header row we supplied appears at the end.
        String expectedSuffix = "<tr><th>col</th></tr>";
        assertThat("Header should end with the custom header row", header,
                Matchers.endsWith(expectedSuffix));
    }
}
