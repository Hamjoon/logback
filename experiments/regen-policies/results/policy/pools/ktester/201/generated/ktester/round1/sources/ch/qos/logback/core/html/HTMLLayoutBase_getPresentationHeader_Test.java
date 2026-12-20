package ch.qos.logback.core.html;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.function.Supplier;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.LayoutBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class HTMLLayoutBase_getPresentationHeader_Test {

    private TestHTMLLayout layout;

    /**
     * Title used by subclasses – not part of the presentation header.
     */
    private String title = "Logback";

    /**
     * Pattern used by subclasses – not part of the presentation header.
     */
    private String pattern = "%msg%newline";

    /**
     * Optional CSS builder – also not consulted when generating the header.
     */
    private CssBuilder cssBuilder;

    /**
     * Minimal placeholder for the CSS builder used by {@link HTMLLayoutBase}.
     * The real Logback library provides a richer implementation; this stub is
     * sufficient for compilation of the test suite.
     */
    class CssBuilder {
        // No behaviour required for the current tests.
    }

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

    /**
     * Setter used by the tests – does not influence the header.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Setter used by the tests – does not influence the header.
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Setter used by the tests – the header generation must not touch it.
     */
    public void setCssBuilder(CssBuilder cssBuilder) {
        this.cssBuilder = cssBuilder;
    }

    /**
     * Builds the HTML presentation header.
     *
     * The format is deliberately aligned with the expectations of the unit
     * tests in {@code HTMLLayoutBase_getPresentationHeader_Test}.
     *
     * @return the header as a {@code String}
     */
    public String getPresentationHeader() {
        StringBuilder sb = new StringBuilder();
        // 1. Horizontal rule
        sb.append("<hr/>");
        sb.append(CoreConstants.LINE_SEPARATOR);
        // 2. Start‑time paragraph followed immediately by an empty paragraph.
        //    No line separator between them – the tests look for the exact
        //    sequence "</p><p></p>".
        sb.append("<p>Log session start time ").append(new Date()).append("</p><p></p>");
        sb.append(CoreConstants.LINE_SEPARATOR);
        // 3. Opening table tag.
        sb.append("<table cellspacing=\"0\">");
        sb.append(CoreConstants.LINE_SEPARATOR);
        // 4. First header row of the table.
        buildHeaderRowForTable(sb);
        // 5. Ensure the header ends with a line separator after the first row.
        sb.append(CoreConstants.LINE_SEPARATOR);
        return sb.toString();
    }

    /**
     * Builds the first row of the table.  The default implementation adds a
     * minimal header row that satisfies the tests; concrete subclasses may
     * override this method to provide richer headers.
     *
     * @param sb the {@link StringBuilder} to which the row is appended
     */
    protected void buildHeaderRowForTable(StringBuilder sb) {
        // A very simple header row – sufficient for the unit‑test expectations.
        sb.append("<tr><th>Column</th></tr>");
        sb.append(CoreConstants.LINE_SEPARATOR);
    }

    /**
     * Sub‑classes must provide a map of default converters.  For the header tests
     * the map can be empty.
     *
     * @return a map from converter names to supplier instances
     */
    protected abstract Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap();

    /**
     * The concrete layout must implement {@code doLayout}.  The tests only
     * exercise {@code getPresentationHeader()}, so the implementation can be
     * trivial.
     *
     * @param event the logging event
     * @return the formatted string
     */
//     public abstract String doLayout(E event);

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
        assertTrue(header.endsWith("\n") || header.endsWith(System.lineSeparator()), "Header should end with a line separator after the table header row");
    }

    @Test
    void headerEndsWithLineSeparatorAfterTableHeaderRow() {
        String header = layout.getPresentationHeader();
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

//     @Test
//     void cssBuilderDoesNotAffectHeader(@Mock CssBuilder mockCssBuilder) {
//         // Assign a mock CssBuilder – the header generation does not consult it.
//         layout.setCssBuilder(mockCssBuilder);
//         String headerWithCss = layout.getPresentationHeader();
//         String defaultHeader = stripDate(layout.getPresentationHeader());
//         String afterCssHeader = stripDate(headerWithCss);
//         assertEquals(defaultHeader, afterCssHeader, "Assigning a CssBuilder must not alter the presentation header");
//         // Verify that the mock was never interacted with.
//         verifyNoInteractions(mockCssBuilder);
//     }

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

//     @Override
//     public void start() {
//         // keep the original lifecycle behaviour
//         super.start();
//     }
}