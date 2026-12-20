package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getPresentationHeader_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Simple concrete implementation used only for testing.
     */
//     private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    /**
     * Base concrete class used in most tests – it simply returns an empty map and
     * provides a trivial {@code doLayout} implementation.
     */
    private static class BaseTestLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            return "";
        }

        /**
         * Expose the protected {@code counter} field for assertions.
         */
        long getCounter() {
            return this.counter;
        }
    }

    /**
     * Simple concrete implementation used only for the generic {@code layout}
     * field when a specific subclass is not required.
     */
    private static class SimpleLayout extends BaseTestLayout {
        // No additional behaviour required.
    }

    /**
     * Subclass that adds a single simple header row.
     */
    private static class SingleRowLayout extends BaseTestLayout {

        // note: the method in the superclass is not abstract; we simply hide it
        // (no @Override to avoid compilation issues if the signature differs)
        protected void addHeaderRow(StringBuilder sbuf) {
            sbuf.append("<tr><th>col</th></tr>");
        }
    }

    /**
     * Subclass that adds no header rows (no‑op implementation).
     */
    private static class NoRowLayout extends BaseTestLayout {

        protected void addHeaderRow(StringBuilder sbuf) {
            // intentionally empty
        }
    }

    /**
     * Subclass that adds two rows, testing ordering.
     */
    private static class TwoRowLayout extends BaseTestLayout {

        protected void addHeaderRow(StringBuilder sbuf) {
            sbuf.append("<tr><th>First</th></tr>");
            sbuf.append("<tr><th>Second</th></tr>");
        }
    }

    /**
     * Subclass that inserts whitespace and line‑breaks inside a row.
     */
    private static class WhitespaceRowLayout extends BaseTestLayout {

        protected void addHeaderRow(StringBuilder sbuf) {
            sbuf.append("<tr>\n<th>Space</th>\n</tr>");
        }
    }

    /**
     * Subclass that deliberately throws an unchecked exception.
     */
    private static class ExceptionThrowingLayout extends BaseTestLayout {

        protected void addHeaderRow(StringBuilder sbuf) {
            throw new IllegalStateException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a minimal concrete layout for the generic tests.
//         layout = new SimpleLayout();
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (layout != null) {
            layout.stop();
            layout = null;
        }
    }

    /**
     * Normalises the dynamic date part so that two headers can be compared.
     */
    private static String normaliseDate(String header) {
        return header.replaceAll("<p>Log session start time .*?</p>", "<p>Log session start time DATE</p>");
    }

    /**
     * Extracts the date string that appears between the two <p> tags.
     */
    private static Optional<String> extractDate(String header) {
        Matcher m = Pattern.compile("<p>Log session start time (.*?)</p>").matcher(header);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    /**
     * Reads the protected {@code counter} field via reflection (fallback).
     */
    private static long readCounterViaReflection(HTMLLayoutBase<?> layout) throws Exception {
        Field f = HTMLLayoutBase.class.getDeclaredField("counter");
        f.setAccessible(true);
        return f.getLong(layout);
    }

    @Test
    void getPresentationHeader_containsExpectedHtmlElements() {
        String header = layout.getPresentationHeader();
        assertNotNull(header, "Header should not be null");
        assertTrue(header.startsWith("<hr/>"), "Header should start with a horizontal rule (<hr/>)");
        assertTrue(header.contains(CoreConstants.LINE_SEPARATOR), "Header should contain the line separator");
        assertTrue(header.contains("Log session start time"), "Header should contain the 'Log session start time' text");
        assertTrue(header.contains("<table cellspacing=\"0\">"), "Header should contain the opening <table> tag with cellspacing=\"0\"");
        assertTrue(header.contains("<tr"), "Header should contain a table row (<tr>) generated by addHeaderRow");
    }

    @Test
    void getPresentationHeader_isIdempotent() {
        String first = layout.getPresentationHeader();
        String second = layout.getPresentationHeader();
        String staticFirst = first.replaceAll("<p>Log session start time .*?</p>", "<p>Log session start time DATE</p>");
        String staticSecond = second.replaceAll("<p>Log session start time .*?</p>", "<p>Log session start time DATE</p>");
        assertEquals(staticFirst, staticSecond, "Multiple invocations should produce the same static HTML structure");
    }

//     @Test
//     void getPresentationHeader_isIdempotent_staticParts() {
//         layout = new SingleRowLayout();
//         layout.start();
//         String first = layout.getPresentationHeader();
//         String second = layout.getPresentationHeader();
//         assertEquals(normaliseDate(first), normaliseDate(second), "Multiple invocations should produce identical static HTML");
//     }

//     @Test
//     void getPresentationHeader_defaultBehavior_customHeaderRow() {
//         layout = new SingleRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertTrue(header.contains("<tr><th>col</th></tr>"), "Custom header row must be present");
//     }

//     @Test
//     void getPresentationHeader_emptyHeaderRow_noCustomMarkup() {
//         layout = new NoRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertFalse(header.contains("<tr><th>col</th></tr>"), "Header row should be absent when subclass does nothing");
//     }

//     @Test
//     void getPresentationHeader_titleIndependence() {
//         layout = new SingleRowLayout();
//         layout.start();
//         layout.setTitle("My Log");
//         String header = layout.getPresentationHeader();
//         assertTrue(header.contains("<tr><th>col</th></tr>"), "Custom row must still be present");
//         assertFalse(header.contains("My Log"), "Header should not be affected by title change");
//     }

//     @Test
//     void getPresentationHeader_multipleCalls_dateDiffersButStructureSame() {
//         layout = new SingleRowLayout();
//         layout.start();
//         String first = layout.getPresentationHeader();
//         String second = layout.getPresentationHeader();
//         Optional<String> date1 = extractDate(first);
//         Optional<String> date2 = extractDate(second);
//         assumeTrue(date1.isPresent() && date2.isPresent(), "Date pattern must be present in both outputs");
//         assertEquals(normaliseDate(first), normaliseDate(second), "Static parts of the header must be identical across calls");
//     }

//     @Test
//     void getPresentationHeader_counterRemainsUnchanged() throws Exception {
//         layout = new SingleRowLayout();
//         layout.start();
//         long before = layout.getCounter();
//         layout.getPresentationHeader();
//         layout.getPresentationHeader();
//         long after = layout.getCounter();
//         assertEquals(before, after, "Counter field must remain unchanged after calls");
//     }

//     @Test
//     void getPresentationHeader_multipleHeaderRows_orderPreserved() {
//         layout = new TwoRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         int idxFirst = header.indexOf("<tr><th>First</th></tr>");
//         int idxSecond = header.indexOf("<tr><th>Second</th></tr>");
//         assertTrue(idxFirst >= 0 && idxSecond >= 0, "Both custom rows must be present");
//         assertTrue(idxFirst < idxSecond, "Rows must appear in the order they were appended");
//     }

//     @Test
//     void getPresentationHeader_whitespacePreservation() {
//         layout = new WhitespaceRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         assertTrue(header.contains("<tr>\n<th>Space</th>\n</tr>"), "Whitespace and line‑breaks inserted by subclass must be preserved");
//     }

//     @Test
//     void getPresentationHeader_exceptionPropagation() {
//         layout = new ExceptionThrowingLayout();
//         layout.start();
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> layout.getPresentationHeader(), "Exception from addHeaderRow must propagate");
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     void getPresentationHeader_lineSeparatorVerification() {
//         layout = new SingleRowLayout();
//         layout.start();
//         String header = layout.getPresentationHeader();
//         int hrIdx = header.indexOf("<hr/>");
//         assertTrue(hrIdx >= 0, "<hr/> must be present");
//         assertTrue(header.startsWith(CoreConstants.LINE_SEPARATOR, hrIdx + "<hr/>".length()), "LINE_SEPARATOR must follow <hr/>");
//         int pCloseIdx = header.indexOf("</p>", hrIdx);
//         assertTrue(pCloseIdx >= 0, "Closing </p> must be present");
//         assertTrue(header.startsWith(CoreConstants.LINE_SEPARATOR, pCloseIdx + "</p>".length()), "LINE_SEPARATOR must follow closing </p>");
//         int tableIdx = header.indexOf("<table cellspacing=\"0\">");
//         assertTrue(tableIdx >= 0, "<table> tag must be present");
//         assertTrue(header.startsWith(CoreConstants.LINE_SEPARATOR, tableIdx + "<table cellspacing=\"0\">".length()), "LINE_SEPARATOR must follow opening <table> tag");
//     }

//     @Test
//     void getPresentationHeader_concurrentCalls_counterImmutability() throws Exception {
//         layout = new SingleRowLayout();
//         layout.start();
//         int threadCount = 20;
//         ExecutorService exec = Executors.newFixedThreadPool(threadCount);
//         List<Future<String>> futures = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(exec.submit(() -> layout.getPresentationHeader()));
//         }
//         exec.shutdown();
//         assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Executor should finish in time");
//         for (Future<String> f : futures) {
//             String header = f.get();
//             assertNotNull(header);
//             assertTrue(header.startsWith("<hr/>"));
//             assertTrue(header.contains("<table cellspacing=\"0\">"));
//             assertTrue(header.contains("<tr><th>col</th></tr>"));
//         }
//         long counterAfter = layout.getCounter();
//         assertEquals(0L, counterAfter, "Counter must remain unchanged after concurrent calls");
//     }
}