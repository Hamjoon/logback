package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return new HashMap<>();
            }
        };

        // Use a custom title to verify that the title is correctly injected
        // into both the <title> tag and the <h2> heading.
        String customTitle = "My Test Title – HTMLLayoutBase";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Basic sanity checks on the returned HTML fragment.
        assertNotNull("Header must not be null", header);
        assertThat(header, Matchers.startsWith("<!DOCTYPE html"));
        assertThat(header, Matchers.containsString("<title>" + customTitle + "</title>"));
        assertThat(header, Matchers.containsString("<h2>" + customTitle + "</h2>"));
        // Verify that the CSS part that Logback always emits is present.
        assertThat(header, Matchers.containsString("background: #336699"));
        // Ensure the opening of the table is present – the method stops before column headers.
        assertThat(header, Matchers.containsString("<table"));
        assertThat(header, Matchers.containsString("<tr>"));
    }
}
