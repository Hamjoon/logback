package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests the {@link HTMLLayoutBase#getPresentationHeader()} method.
 * The test creates a minimal concrete subclass of {@link HTMLLayoutBase}
 * (the abstract {@code buildHeaderRowForTable} method is overridden with a no‑op)
 * and verifies that the generated header contains the expected static fragments
 * as well as a date string.
 */
public class HTMLLayoutBase_getPresentationHeader_11_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Arrange: create a concrete instance with an empty header row implementation
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected void buildHeaderRowForTable(StringBuilder sbuf) {
                // no header columns for this test
            }

            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // No converters are needed for this test
                return Collections.emptyMap();
            }
        };

        // Act: obtain the presentation header
        String header = layout.getPresentationHeader();

        // Assert: static fragments must be present
        assertThat(header, Matchers.containsString("<hr/>"));
        assertThat(header, Matchers.containsString("<p>Log session start time "));
        assertThat(header, Matchers.containsString("</p><p></p>"));
        assertThat(header, Matchers.containsString("<table cellspacing=\"0\">"));

        // Assert: line separators are used where the implementation expects them
        String ls = CoreConstants.LINE_SEPARATOR;
        // there should be at least three line separators (after <hr/>, after </p><p></p>, before <table>)
        int expectedCount = 3;
        int actualCount = header.split(ls, -1).length - 1;
        assertEquals("Unexpected number of line separators", expectedCount, actualCount);

        // Assert: the date part is a parsable date (we only check that it is non‑empty)
        int start = header.indexOf("<p>Log session start time ") + "<p>Log session start time ".length();
        int end   = header.indexOf("</p>", start);
        assertTrue("Date string not found", start >= 0 && end > start);
        String dateString = header.substring(start, end).trim();
        assertFalse("Date string should not be empty", dateString.isEmpty());

        // The header should end with the opening <table> tag followed by a line separator
        String expectedSuffix = "<table cellspacing=\"0\">" + ls;
        assertTrue("Header does not end with expected table opening", header.endsWith(expectedSuffix));
    }
}
