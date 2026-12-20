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

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SDTest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} that supplies the
     * required {@code getDefaultConverterMap()} method and exposes {@code setCss}
     * as a public method for the test.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test we do not need any converters.
            return Collections.emptyMap();
        }

        /** Expose the protected {@code setCss} method as public for the test. */
        public void setCssPublic(String css) {
            setCss(css);
        }
    }

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the test layout.
        TestLayout layout = new TestLayout();

        // Verify the default header contains the default title.
        String defaultHeader = layout.getFileHeader();
        assertNotNull("Header must not be null", defaultHeader);
        assertThat("Default header should contain the default title",
                defaultHeader, Matchers.containsString("<title>" + layout.getTitle() + "</title>"));

        // Set a custom title and CSS and verify they appear in the generated header.
        layout.setTitle("Custom Log Title");
        layout.setCssPublic("body { background:#f0f0f0; }");

        String customHeader = layout.getFileHeader();
        assertNotNull("Custom header must not be null", customHeader);
        assertThat("Custom header should contain the custom title",
                customHeader, Matchers.containsString("<title>Custom Log Title</title>"));
        assertThat("Custom header should contain the custom CSS",
                customHeader, Matchers.containsString("body { background:#f0f0f0; }"));
    }
}
