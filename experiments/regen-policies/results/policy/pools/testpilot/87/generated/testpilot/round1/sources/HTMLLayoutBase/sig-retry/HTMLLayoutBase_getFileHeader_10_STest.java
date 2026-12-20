package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getFileHeader_10_STest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide the minimal set of converters required for the test pattern
                Map<String, String> map = new HashMap<>();
                map.put("date", "ch.qos.logback.classic.pattern.DateConverter");
                map.put("level", "ch.qos.logback.classic.pattern.LevelConverter");
                map.put("msg", "ch.qos.logback.classic.pattern.MessageConverter");
                return map;
            }
        };

        // Supply a minimal context (required for start())
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // Use a known pattern so we can predict the column headers
        layout.setPattern("%date %level %msg");
        // Initialise the layout (parses the pattern)
        layout.start();

        // Invoke the method under test
        String header = layout.getFileHeader();

        // Basic sanity checks
        assertNotNull("Header must not be null", header);
        assertThat(header, startsWith("<!DOCTYPE html>"));
        assertThat(header, containsString("<table"));
        assertThat(header, containsString("<tr>"));

        // Verify that each converter name from the pattern appears as a table header
        assertThat(header, containsString("<th>date</th>"));
        assertThat(header, containsString("<th>level</th>"));
        assertThat(header, containsString("<th>msg</th>"));

        // The header should end with the closing of the first row
        assertThat(header.trim(), endsWith("</tr>"));
    }
}
