package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SDTest {

    @Test
    public void testGetFileHeader() {
        // Arrange – create a concrete layout instance (HTMLLayout is a concrete subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Act – obtain the file header
        String header = layout.getFileHeader();

        // Assert – basic sanity checks
        assertNotNull("Header must not be null", header);
        assertTrue("Header should start with a DOCTYPE declaration",
                header.startsWith("<!DOCTYPE html"));

        // Verify that the essential HTML fragments are present
        assertThat(header, Matchers.containsString("<html>"));
        assertThat(header, Matchers.containsString("<head>"));
        assertThat(header, Matchers.containsString("<title>Logback Log Viewer</title>"));
        assertThat(header, Matchers.containsString("<style type=\"text/css\">"));
        assertThat(header, Matchers.containsString("<table>"));
        assertThat(header, Matchers.containsString("<tr>"));
        assertThat(header, Matchers.containsString("<th>Time</th>"));
        assertThat(header, Matchers.containsString("<th>Level</th>"));
        assertThat(header, Matchers.containsString("<th>Thread</th>"));
        assertThat(header, Matchers.containsString("<th>Logger</th>"));
        assertThat(header, Matchers.containsString("<th>Message</th>"));

        // The header should finish the opening row of the table
        assertTrue("Header should end with the closing </tr> of the column header row",
                header.trim().endsWith("</tr>"));
    }
}
