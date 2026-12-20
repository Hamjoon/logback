package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_STest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of HTMLLayoutBase by providing the required abstract method.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No custom converters are needed for this test.
                return Collections.emptyMap();
            }
        };

        // Set a custom title to verify that the title is correctly inserted.
        String customTitle = "My Test Title";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Basic sanity checks.
        assertNotNull("Header should not be null", header);
        assertFalse("Header should not be empty", header.isEmpty());

        // Verify that the header starts with the expected DOCTYPE declaration.
        assertThat(header, Matchers.startsWith("<!DOCTYPE html"));

        // Verify that the custom title appears inside the <title> element.
        assertThat(header, Matchers.containsString("<title>" + customTitle + "</title>"));

        // Verify that the charset meta tag uses the default charset (UTF-8).
        String expectedMeta = "<meta http-equiv=\"Content-Type\" content=\"text/html; charset="
                + CoreConstants.UTF_8_CHARSET.name() + "\">";
        assertThat(header, Matchers.containsString(expectedMeta));

        // Verify that a table element is opened (the layout always creates a table for log entries).
        assertThat(header, Matchers.containsString("<table"));
        assertThat(header, Matchers.containsString("<tr>"));
    }
}
