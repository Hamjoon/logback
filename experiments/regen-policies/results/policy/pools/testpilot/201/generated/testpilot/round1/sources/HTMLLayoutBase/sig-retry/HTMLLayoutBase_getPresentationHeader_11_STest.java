package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getPresentationHeader()}.
 */
public class HTMLLayoutBase_getPresentationHeader_11_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of HTMLLayoutBase by providing the required
        // abstract method implementation.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, Supplier<Converter>> getDefaultConverterSupplierMap() {
                // For this test we do not need any converters, so return an empty map.
                return new HashMap<>();
            }
        };

        // Set a custom title to verify that the title is correctly embedded in the header.
        String customTitle = "MyCustomLogTitle";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Basic sanity checks.
        assertNotNull("Header should not be null", header);
        assertFalse("Header should not be empty", header.isEmpty());

        // Verify that the header contains the expected HTML fragments.
        assertThat(header, Matchers.allOf(
                Matchers.containsString("<!DOCTYPE html"),
                Matchers.containsString("<html>"),
                Matchers.containsString("<head>"),
                Matchers.containsString("<title>" + customTitle + "</title>"),
                Matchers.containsString("<h2>" + customTitle + "</h2>"),
                Matchers.containsString("<body>"),
                Matchers.containsString("<table")
        ));

        // Ensure the header contains the opening of the table (the layout adds rows later).
        assertTrue("Header should contain the opening <table> tag",
                header.contains("<table"));
    }
}
