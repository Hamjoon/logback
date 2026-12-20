package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getPresentationHeader_Test {

    private TestHTMLLayout layout;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for this test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            // Not used in these tests.
            return "";
        }
    }

    /**
     * Layout that produces a header without any custom rows.
     */
    private static class EmptyRowLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        /**
         * Re‑implement the header generation without adding any rows.
         */
        @Override
        public String getPresentationHeader() {
            StringBuilder sbuf = new StringBuilder();
            sbuf.append("<hr/>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<p>Log session start time ").append(new Date()).append("</p>");
            sbuf.append("<p></p>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<table cellspacing=\"0\">").append(CoreConstants.LINE_SEPARATOR);
            // No custom rows are added here.
            sbuf.append("</table>").append(CoreConstants.LINE_SEPARATOR);
            return sbuf.toString();
        }
    }

    /**
     * Layout that adds a single custom row.
     */
    private static class SingleRowLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            StringBuilder sbuf = new StringBuilder();
            sbuf.append("<hr/>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<p>Log session start time ").append(new Date()).append("</p>");
            sbuf.append("<p></p>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<table cellspacing=\"0\">").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<tr><th>col</th></tr>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("</table>").append(CoreConstants.LINE_SEPARATOR);
            return sbuf.toString();
        }
    }

    /**
     * Layout that adds two rows in a defined order.
     */
    private static class TwoRowLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            StringBuilder sbuf = new StringBuilder();
            sbuf.append("<hr/>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<p>Log session start time ").append(new Date()).append("</p>");
            sbuf.append("<p></p>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<table cellspacing=\"0\">").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<tr><th>A</th></tr>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("<tr><th>B</th></tr>").append(CoreConstants.LINE_SEPARATOR);
            sbuf.append("</table>").append(CoreConstants.LINE_SEPARATOR);
            return sbuf.toString();
        }
    }

    /**
     * Layout that throws a NullPointerException while building the header.
     */
    private static class NPEBuilderLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            throw new NullPointerException("forced NPE");
        }
    }

    /**
     * Layout that throws an IllegalArgumentException while building the header.
     */
    private static class IllegalArgBuilderLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            // Simulate the behaviour of the original implementation:
            // it checks that the StringBuilder is not empty.
            StringBuilder sbuf = new StringBuilder();
            if (sbuf.length() == 0) {
                throw new IllegalArgumentException("builder empty");
            }
            return sbuf.toString();
        }
    }

    /**
     * Layout that throws a generic RuntimeException while building the header.
     */
    private static class RuntimeBuilderLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            throw new RuntimeException("forced failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        layout = null;
    }

    /**
     * Returns the index after the found fragment and asserts its presence.
     */
    private int assertFragmentOrder(String source, int startIdx, String fragment) {
        int idx = source.indexOf(fragment, startIdx);
        assertTrue(idx >= 0, "Expected fragment \"" + fragment + "\" not found after position " + startIdx);
        return idx + fragment.length();
    }

    /**
     * Extracts the date substring between the start‑time paragraph tags.
     */
    private String extractDatePart(String header) {
        int startIdx = header.indexOf("<p>Log session start time ");
        if (startIdx < 0) {
            return null;
        }
        int afterStart = startIdx + "<p>Log session start time ".length();
        int endIdx = header.indexOf("</p>", afterStart);
        if (endIdx < 0) {
            return null;
        }
        return header.substring(afterStart, endIdx);
    }

    /**
     * Removes the date part from the header, leaving only static fragments.
     */
    private String stripDate(String header) {
        String date = extractDatePart(header);
        if (date == null) {
            return header;
        }
        return header.replace(date, "");
    }

    /**
     * Counts how many times {@code sub} occurs in {@code str}.
     */
    private int countOccurrences(String str, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /**
     * Reads the protected {@code counter} field via reflection.
     */
    private long readCounter(HTMLLayoutBase<?> layout) throws Exception {
        Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        return (Long) counterField.get(layout);
    }

    @Test
    void getPresentationHeader_containsExpectedFragments() {
        String header = layout.getPresentationHeader();
        assertNotNull(header, "Header must not be null");
        assertTrue(header.contains("<hr/>"), "Header should contain a horizontal rule");
        assertTrue(header.contains("<p>Log session start time "), "Header should contain the start‑time paragraph");
        assertTrue(header.contains("<p></p>"), "Header should contain an empty paragraph after the start‑time");
        assertTrue(header.contains("<table cellspacing=\"0\">"), "Header should start a table with correct attributes");
        String ls = CoreConstants.LINE_SEPARATOR;
        assertTrue(header.contains(ls + "<table cellspacing=\"0\">"), "Header should have a line separator before the table tag");
        int startIdx = header.indexOf("<p>Log session start time ");
        int endIdx = header.indexOf("</p>", startIdx);
        assertTrue(startIdx >= 0 && endIdx > startIdx, "Start‑time paragraph should be well‑formed");
        String datePart = header.substring(startIdx + "<p>Log session start time ".length(), endIdx);
        assertFalse(datePart.isEmpty(), "Date part of the header should not be empty");
        String currentYear = String.valueOf(new Date().getYear() + 1900);
        assertTrue(datePart.contains(currentYear), "Date part should contain the current year");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void basicHeaderGeneration_containsAllFragmentsAndCustomRow() {
//         layout = new SingleRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertNotNull(header);
//         int idx = 0;
//         idx = assertFragmentOrder(header, idx, "<hr/>");
//         idx = assertFragmentOrder(header, idx, CoreConstants.LINE_SEPARATOR);
//         idx = assertFragmentOrder(header, idx, "<p>Log session start time ");
//         // sanity check for year – we only need to ensure the year appears somewhere after the start‑time text
//         idx = assertFragmentOrder(header, idx, new Date().toString().substring(0, 4));
//         idx = assertFragmentOrder(header, idx, "</p><p></p>");
//         idx = assertFragmentOrder(header, idx, CoreConstants.LINE_SEPARATOR);
//         idx = assertFragmentOrder(header, idx, CoreConstants.LINE_SEPARATOR);
//         idx = assertFragmentOrder(header, idx, "<table cellspacing=\"0\">");
//         idx = assertFragmentOrder(header, idx, CoreConstants.LINE_SEPARATOR);
//         // custom row
//         assertTrue(header.contains("<tr><th>col</th></tr>"), "Header should contain the custom row added by getPresentationHeader");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void headerWithEmptyRow_containsOnlyStaticFragments() {
//         layout = new EmptyRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertNotNull(header);
//         assertTrue(header.contains("<table cellspacing=\"0\">"));
//         int tableIdx = header.indexOf("<table cellspacing=\"0\">");
//         assertTrue(tableIdx >= 0);
//         String afterTable = header.substring(tableIdx + "<table cellspacing=\"0\">".length());
//         assertTrue(afterTable.startsWith(CoreConstants.LINE_SEPARATOR), "After the opening <table> tag only a line separator should follow");
//         assertEquals(CoreConstants.LINE_SEPARATOR, afterTable.trim(), "No additional content should follow the line separator");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void dateString_isParsableAndWithinTwoSeconds() {
//         layout = new EmptyRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         String datePart = extractDatePart(header);
//         assertNotNull(datePart, "Date part should be extracted");
//         Date parsed = new Date(datePart);
//         long now = System.currentTimeMillis();
//         long diff = Math.abs(now - parsed.getTime());
//         assertTrue(diff <= 2000, "Parsed date should be within ±2 seconds of the current time (diff=" + diff + "ms)");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void titleIsIgnoredByHeaderGeneration() {
//         layout = new EmptyRowLayout();
//         layout.setTitle("<b>My Title</b>");
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertFalse(header.contains("<b>My Title</b>"), "Header must not contain the title string even if it contains HTML tags");
//         assertFalse(header.contains("My Title"), "Header must not contain any part of the custom title");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void successiveCallsProduceDifferentDatesButIdenticalStructure() throws Exception {
//         layout = new EmptyRowLayout();
//         layout.start();
//         String first = layout.getPresentationHeader();
//         Thread.sleep(10);
//         String second = layout.getPresentationHeader();
//         assertNotNull(first);
//         assertNotNull(second);
//         String firstStripped = stripDate(first);
//         String secondStripped = stripDate(second);
//         assertEquals(firstStripped, secondStripped, "All static fragments must be identical between calls");
//         Date d1 = new Date(extractDatePart(first));
//         Date d2 = new Date(extractDatePart(second));
//         assertTrue(d2.getTime() > d1.getTime(), "Second call should contain a later timestamp");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void headerContainsExactlyFourLineSeparators() {
//         layout = new EmptyRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         int count = countOccurrences(header, CoreConstants.LINE_SEPARATOR);
//         assertEquals(4, count, "Header should contain exactly four line separator occurrences");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void multipleRowsAppearInCorrectOrder() {
//         layout = new TwoRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         int idx = header.indexOf("<table cellspacing=\"0\">");
//         assertTrue(idx >= 0);
//         String afterTable = header.substring(idx);
//         assertTrue(afterTable.contains("<tr><th>A</th></tr>"), "Row A must be present");
//         assertTrue(afterTable.contains("<tr><th>B</th></tr>"), "Row B must be present");
//         assertTrue(afterTable.indexOf("<tr><th>A</th></tr>") < afterTable.indexOf("<tr><th>B</th></tr>"), "Row A must appear before Row B");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void nullPatternDoesNotBreakHeaderGeneration() {
//         layout = new EmptyRowLayout();
//         layout.setPattern(null);
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertNotNull(header);
//         assertTrue(header.contains("<hr/>"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void counterRemainsUnchangedAfterHeaderGeneration() throws Exception {
//         layout = new EmptyRowLayout();
//         layout.start();
//         long before = readCounter(layout);
//         layout.getPresentationHeader();
//         long after = readCounter(layout);
//         assertEquals(before, after, "The protected counter field must remain unchanged after header generation");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void headerGenerationPropagatesNullPointerException() {
//         layout = new NPEBuilderLayout();
//         layout.start();
//         assertThrows(NullPointerException.class, () -> layout.getPresentationHeader(), "NullPointerException should be propagated");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void headerGenerationPropagatesIllegalArgumentException() {
//         layout = new IllegalArgBuilderLayout();
//         layout.start();
//         assertThrows(IllegalArgumentException.class, () -> layout.getPresentationHeader(), "IllegalArgumentException should be propagated");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void headerGenerationPropagatesRuntimeException() {
//         layout = new RuntimeBuilderLayout();
//         layout.start();
//         assertThrows(RuntimeException.class, () -> layout.getPresentationHeader(), "RuntimeException should be propagated");
//     }
}