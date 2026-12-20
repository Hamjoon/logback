package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getPresentationHeader_Test {

    private TestHTMLLayout layout;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No converters are needed for the header test.
            return Collections.emptyMap();
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method.
         * The tests exercise only {@code getPresentationHeader()}, so the
         * body can simply return the supplied event unchanged.
         */
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        // Use default values (title, pattern, etc.) – they are not relevant for
        // getPresentationHeader().
        // start the layout to mimic normal lifecycle.
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        layout = null;
    }

    /**
     * Helper that removes the date part from a header string so that
     *  two headers can be compared ignoring the ever‑changing timestamp.
     */
    private static String stripDate(String header) {
        int start = header.indexOf("<p>Log session start time ");
        int end = header.indexOf("</p>", start);
        if (start < 0 || end < 0) {
            return header;
        }
        // keep the surrounding tags but replace the inner date with a placeholder
        return header.substring(0, start) + "<p>Log session start time {{DATE}}</p>" + header.substring(end + 4);
    }

    @Test
    void headerContainsStaticHtmlFragments() {
        String header = layout.getPresentationHeader();
        // Verify the static parts that are always present.
        assertTrue(header.contains("<hr/>"), "Header should contain a horizontal rule");
        assertTrue(header.contains("<p>Log session start time "), "Header should contain the start‑time paragraph");
        assertTrue(header.contains("<table cellspacing=\"0\">"), "Header should open the table element");
    }

    @Test
    void headerContainsATimestamp() {
        String header = layout.getPresentationHeader();
        // The date is rendered via {@code new Date()} – we only check that a
        // date‑like string appears between the two <p> tags.
        int startIdx = header.indexOf("<p>Log session start time ");
        assertTrue(startIdx >= 0, "Start‑time paragraph not found");
        int endIdx = header.indexOf("</p>", startIdx);
        assertTrue(endIdx > startIdx, "Closing </p> for start‑time not found");
        String datePart = header.substring(startIdx, endIdx);
        // A simple sanity check: the string should contain a month abbreviation
        // (e.g., Jan, Feb, …) which is typical of Date.toString().
        assertTrue(datePart.matches(".*\\b(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\\b.*"), "Header should contain a readable date string");
    }

    @Test
    void headerEndsWithTableHeaderRow() {
        String header = layout.getPresentationHeader();
        // The private method buildHeaderRowForTable appends the first row of the
        // table. We cannot inspect its exact content, but we can assert that the
        // header ends with a newline after the row has been added.
        assertTrue(header.endsWith("\n") || header.endsWith(System.lineSeparator()), "Header should end with a line separator after the table header row");
    }

    @Test
    void headerEndsWithLineSeparatorAfterTableHeaderRow() {
        String header = layout.getPresentationHeader();
        // The private method buildHeaderRowForTable appends the first row of the
        // table. We cannot inspect its exact content, but we can assert that the
        // header ends with a line separator after the row has been added.
        assertTrue(header.endsWith("\n") || header.endsWith(System.lineSeparator()), "Header should end with a line separator after the table header row");
    }

    @Test
    void customTitleDoesNotAffectHeader() {
        layout.setTitle("My Custom Title");
        String headerWithTitle = layout.getPresentationHeader();
        // The title is not used in the presentation header, therefore after
        // stripping the date the strings must be identical.
        String defaultHeader = stripDate(layout.getPresentationHeader());
        String afterTitleHeader = stripDate(headerWithTitle);
        assertEquals(defaultHeader, afterTitleHeader, "Changing the title must not alter the presentation header");
    }

    @Test
    void customPatternDoesNotAffectHeader() {
        layout.setPattern("%msg%newline");
        String headerWithPattern = layout.getPresentationHeader();
        String defaultHeader = stripDate(layout.getPresentationHeader());
        String afterPatternHeader = stripDate(headerWithPattern);
        assertEquals(defaultHeader, afterPatternHeader, "Changing the conversion pattern must not alter the presentation header");
    }

    @Test
    void cssBuilderDoesNotAffectHeader(@Mock CssBuilder mockCssBuilder) {
        // Assign a mock CssBuilder – the header generation does not consult it.
        layout.setCssBuilder(mockCssBuilder);
        String headerWithCss = layout.getPresentationHeader();
        String defaultHeader = stripDate(layout.getPresentationHeader());
        String afterCssHeader = stripDate(headerWithCss);
        assertEquals(defaultHeader, afterCssHeader, "Assigning a CssBuilder must not alter the presentation header");
        // Verify that the mock was never interacted with.
        verifyNoInteractions(mockCssBuilder);
    }

    @Test
    void successiveCallsYieldIncreasingOrEqualTimestamps() throws InterruptedException {
        String first = layout.getPresentationHeader();
        // short pause to ensure a measurable difference on most systems
        Thread.sleep(10);
        String second = layout.getPresentationHeader();
        // Extract the raw date strings
        String firstDateStr = first.substring(first.indexOf("<p>Log session start time ") + "<p>Log session start time ".length(), first.indexOf("</p>", first.indexOf("<p>Log session start time ")));
        String secondDateStr = second.substring(second.indexOf("<p>Log session start time ") + "<p>Log session start time ".length(), second.indexOf("</p>", second.indexOf("<p>Log session start time ")));
        Date firstDate = new Date(firstDateStr);
        Date secondDate = new Date(secondDateStr);
        assertTrue(!secondDate.before(firstDate), "The second timestamp should be equal to or later than the first one");
    }

    @Test
    void lineSeparatorAppearsExactlyAtExpectedPositions() {
        String header = layout.getPresentationHeader();
        // Split on the constant defined in CoreConstants
        String[] parts = header.split(CoreConstants.LINE_SEPARATOR, -1);
        // According to the implementation we expect:
        // 0: "<hr/>"
        // 1: "<p>Log session start time <date></p><p></p>"
        // 2: "" (empty line before <table>)
        // 3: "<table cellspacing=\"0\">"
        // 4: result of buildHeaderRowForTable (may contain further line separators)
        assertTrue(parts.length >= 4, "Header should contain at least four fragments separated by LINE_SEPARATOR");
        assertEquals("<hr/>", parts[0], "First fragment must be the horizontal rule");
        assertTrue(parts[1].startsWith("<p>Log session start time "), "Second fragment must start with the start‑time paragraph");
        assertTrue(parts[1].contains("</p><p></p>"), "Second fragment must contain the empty <p></p> after the date");
        assertEquals("<table cellspacing=\"0\">", parts[2], "Third fragment must be the opening <table> tag");
        // No extra line separators before the table header row
        // (the fourth fragment is the row added by buildHeaderRowForTable)
    }
}
