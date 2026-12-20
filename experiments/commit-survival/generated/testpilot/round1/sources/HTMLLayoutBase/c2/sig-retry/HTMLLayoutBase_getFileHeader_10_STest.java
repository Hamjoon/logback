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
 * <p>
 * The test creates a minimal concrete subclass of {@code HTMLLayoutBase}
 * (the class itself is abstract) and verifies that the returned header
 * string is non‑null and contains the essential HTML elements that the
 * default implementation is expected to produce.
 */
public class HTMLLayoutBase_getFileHeader_10_STest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                // Not relevant for this test.
                return "";
            }

            @Override
            public String getPresentationFooter() {
                // Not relevant for this test.
                return "";
            }

            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Minimal implementation required to make the class concrete.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String fileHeader = layout.getFileHeader();

        // Basic sanity checks.
        assertNotNull("File header must not be null", fileHeader);
        // The default implementation should start with a DOCTYPE or <html> tag.
        assertThat("Header should contain an opening <html> tag", fileHeader,
                Matchers.containsString("<html"));
        // It should contain a <head> section.
        assertThat("Header should contain a <head> section", fileHeader,
                Matchers.containsString("<head"));
        // It should contain a <body> section.
        assertThat("Header should contain a <body> section", fileHeader,
                Matchers.containsString("<body"));
        // The header should end with a line separator (as defined by CoreConstants).
        assertTrue("Header should end with a line separator",
                fileHeader.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
