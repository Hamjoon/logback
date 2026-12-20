package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SDTest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the (normally) abstract HTMLLayoutBase
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            // Provide a minimal implementation of the abstract method.
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // The HTML layout does not need any converters for this test,
                // so we return an empty map.
                return new HashMap<>();
            }
        };

        // Provide a mock Context – HTMLLayoutBase does not use it for the header,
        // but some internal code expects a non‑null context.
        layout.setContext(Mockito.mock(Context.class));

        // 1. Verify the default header contains the default title.
        String defaultHeader = layout.getFileHeader();
        assertNotNull("Header should never be null", defaultHeader);
        // The default title defined in HTMLLayoutBase is "Logback Log Viewer".
        assertThat(defaultHeader, Matchers.containsString("<title>Logback Log Viewer</title>"));
        assertThat(defaultHeader, Matchers.containsString("<h1>Logback Log Viewer</h1>"));
        assertThat(defaultHeader, Matchers.startsWith("<!DOCTYPE html"));

        // 2. Change the title and verify the header reflects the new value.
        String customTitle = "My Custom Log Viewer";
        layout.setTitle(customTitle);
        String customHeader = layout.getFileHeader();
        assertNotNull("Header after title change should never be null", customHeader);
        assertThat(customHeader, Matchers.containsString("<title>" + customTitle + "</title>"));
        assertThat(customHeader, Matchers.containsString("<h1>" + customTitle + "</h1>"));
        // The rest of the structure should still be present.
        assertThat(customHeader, Matchers.containsString("<table"));
        assertThat(customHeader, Matchers.containsString("</html>"));
    }
}
