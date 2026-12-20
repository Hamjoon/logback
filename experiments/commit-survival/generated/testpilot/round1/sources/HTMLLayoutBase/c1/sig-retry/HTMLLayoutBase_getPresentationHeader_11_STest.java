package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getPresentationHeader()}.
 */
public class HTMLLayoutBase_getPresentationHeader_11_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, Converter<?>> getDefaultConverterMap() {
                // Provide an empty converter map for the test.
                return new HashMap<>();
            }
        };

        // Verify the default title is used when none is set.
        String defaultHeader = layout.getPresentationHeader();
        assertThat(defaultHeader, Matchers.containsString("<title>Logback Log Viewer</title>"));
        assertThat(defaultHeader, Matchers.containsString("<h2>Logback Log Viewer</h2>"));
        assertThat(defaultHeader, Matchers.startsWith("<!DOCTYPE html"));

        // Change the title and verify the header reflects the new value.
        layout.setTitle("My Custom Log Viewer");
        String customHeader = layout.getPresentationHeader();

        // The title should appear both in the <title> tag and the <h2> heading.
        assertThat(customHeader, Matchers.containsString("<title>My Custom Log Viewer</title>"));
        assertThat(customHeader, Matchers.containsString("<h2>My Custom Log Viewer</h2>"));

        // The header must still contain the essential HTML structure.
        assertThat(customHeader, Matchers.containsString("<!DOCTYPE html"));
        assertThat(customHeader, Matchers.containsString("<html"));
        assertThat(customHeader, Matchers.containsString("<head>"));
        assertThat(customHeader, Matchers.containsString("<body>"));
        assertThat(customHeader, Matchers.containsString("<table>"));
    }
}
