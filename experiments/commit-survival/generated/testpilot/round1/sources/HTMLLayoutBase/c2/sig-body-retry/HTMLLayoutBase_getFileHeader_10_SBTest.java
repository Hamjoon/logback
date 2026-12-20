package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link HTMLLayoutBase#getFileHeader()} implementation.
 */
public class HTMLLayoutBase_getFileHeader_10_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            public String doLayout(Object event) {
                return "";
            }

            // HTMLLayoutBase requires this method to be implemented.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };

        // Initialise the layout (required for the internal CSS builder).
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setTitle("MyTestTitle");
        layout.start();

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Basic sanity checks – the header must contain the expected fragments.
        assertNotNull("Header should not be null", header);
        assertThat(header, Matchers.startsWith(
                "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""));
        assertThat(header, Matchers.containsString("<html>" + CoreConstants.LINE_SEPARATOR));
        assertThat(header, Matchers.containsString("<head>" + CoreConstants.LINE_SEPARATOR));
        assertThat(header, Matchers.containsString("<title>MyTestTitle</title>"));
        assertThat(header, Matchers.containsString("<body>" + CoreConstants.LINE_SEPARATOR));
        // The header should end with the opening <body> tag (plus a line separator).
        assertTrue("Header should end with <body> line",
                header.trim().endsWith("<body>"));
    }
}
