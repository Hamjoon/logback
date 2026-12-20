package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SBDTest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // No converters are required for this test.
                return Collections.emptyMap();
            }
        };

        // Provide a mock Context to avoid NPEs inside the layout (some code paths expect it).
        layout.setContext(Mockito.mock(Context.class));

        // Set a known title so we can verify it appears in the header.
        String expectedTitle = "MyTestTitle";
        layout.setTitle(expectedTitle);

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Basic sanity checks.
        assertNotNull("Header must not be null", header);
        assertFalse("Header must not be empty", header.isEmpty());

        // Verify that the DOCTYPE declaration is present.
        assertThat(header, Matchers.containsString(
                "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">"));

        // Verify that the <html> and <head> tags are present.
        assertThat(header, Matchers.containsString("<html>"));
        assertThat(header, Matchers.containsString("<head>"));

        // Verify that the title we set appears correctly.
        assertThat(header, Matchers.containsString("<title>" + expectedTitle + "</title>"));

        // Verify that a <body> tag follows the head section.
        String expectedBodyLine = "<body>" + CoreConstants.LINE_SEPARATOR;
        assertThat(header, Matchers.endsWith(expectedBodyLine));
    }
}
