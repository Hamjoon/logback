package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileHeader_10_SBDTest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // not used for this test
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide an empty map – the test does not depend on any converters
                return new HashMap<>();
            }
        };

        // Provide a mock Context (required for start())
        layout.setContext(Mockito.mock(Context.class));

        // Use a custom title so we can verify it appears in the header
        layout.setTitle("MyTestTitle");

        // Initialise internal structures (e.g., cssBuilder)
        layout.start();

        // Invoke the method under test
        String header = layout.getFileHeader();

        // Basic sanity checks
        assertNotNull("Header should not be null", header);
        assertFalse("Header should not be empty", header.isEmpty());

        // Verify that the DOCTYPE declaration is present
        assertTrue("Header must contain the XHTML DOCTYPE",
                header.contains("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""));

        // Verify that the title we set appears correctly
        assertTrue("Header must contain the custom title",
                header.contains("<title>MyTestTitle</title>"));

        // Verify that the opening <body> tag is present and is the last element before the closing newline
        assertTrue("Header must contain the opening <body> tag",
                header.contains("<body>"));
        // Trim trailing whitespace/newlines and ensure it ends with <body>
        assertTrue("Header should end with the <body> tag",
                header.trim().endsWith("<body>"));

        // Verify that line separators used are the one defined by CoreConstants
        String[] lines = header.split(CoreConstants.LINE_SEPARATOR);
        // The header should be composed of multiple lines (at least 7 according to the implementation)
        assertTrue("Header should be split into several lines", lines.length >= 7);
    }
}
