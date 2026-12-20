package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printCSS_Test {

    /**
     * Instance of a minimal concrete subclass used for testing.
     */
    private ViewStatusMessagesServletBase servlet;

    private static class FaultyPrintWriter extends PrintWriter {

        FaultyPrintWriter() {
            super(new StringWriter());
        }

        @Override
        public PrintWriter append(CharSequence csq) {
            throw new RuntimeException("forced failure");
        }

        @Override
        public PrintWriter append(CharSequence csq, int start, int end) {
            throw new RuntimeException("forced failure");
        }

        @Override
        public PrintWriter append(char c) {
            throw new RuntimeException("forced failure");
        }
    }

    private static class ErrorThrowingPrintWriter extends PrintWriter {

        ErrorThrowingPrintWriter() {
            super(new StringWriter());
        }

        @Override
        public PrintWriter append(CharSequence csq) {
            throw new AssertionError("forced error");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete implementation that satisfies the abstract contract.
        servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "dummy title";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // not needed for printCSS tests
                return null;
            }
        };
        servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "dummy title";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // not needed for printCSS tests
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and avoid accidental reuse
        servlet = null;
        servlet = null;
    }

    /**
     * Helper that returns the exact CSS block produced by {@code printCSS}.
     * The method is exercised once with a dummy writer; the resulting string
     * is used as the canonical expected value for several tests.
     */
    private static String expectedCssBlock() {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // The servlet instance is not needed for the static content, but we
        // create a minimal anonymous subclass to call the method.
        ViewStatusMessagesServletBase dummy = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return null;
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                return null;
            }
        };
        dummy.printCSS("ignored", pw);
        pw.flush();
        return sw.toString();
    }

    private static Stream<Arguments> localRefProvider() {
        return Stream.of(Arguments.of((String) null, "null localRef"), Arguments.of("", "empty localRef"), Arguments.of("someRef", "non‑empty localRef"));
    }

    /**
     * Verifies that {@code printCSS} writes the expected CSS fragments to the supplied
     * {@link PrintWriter}. The test captures the output using a {@link StringWriter}
     * and checks for several distinctive lines that must be present.
     */
    @Test
    void printCSS_writesExpectedCss() {
        // GIVEN
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        String dummyContextPath = "/myApp";
        // WHEN
        servlet.printCSS(dummyContextPath, printWriter);
        // Flush to make sure all data is written to the underlying StringWriter
        printWriter.flush();
        // THEN
        String output = stringWriter.toString();
        // Basic structure checks
        assertTrue(output.startsWith("  <STYLE TYPE=\"text/css\">"), "CSS should start with a STYLE tag");
        assertTrue(output.endsWith("  </STYLE>\r\n"), "CSS should end with a closing STYLE tag");
        // Verify presence of key CSS rules
        assertAll("CSS fragments", () -> assertTrue(output.contains(".warn  { font-weight: bold; color: #FF6600;}"), "Warn style should be present"), () -> assertTrue(output.contains(".error { font-weight: bold; color: #CC0000;}"), "Error style should be present"), () -> assertTrue(output.contains("table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }"), "Table rule should be present"), () -> assertTrue(output.contains("tr.even { background: #FFFFFF; }"), "Even row rule should be present"), () -> assertTrue(output.contains("tr.odd  { background: #EAEAEA; }"), "Odd row rule should be present"), () -> assertTrue(output.contains("td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }"), "Date cell rule should be present"), () -> assertTrue(output.contains("td.level { text-align: right; }"), "Level cell rule should be present"), () -> assertTrue(output.contains("tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }"), "Header row rule should be present"), () -> assertTrue(output.contains("td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}"), "Exception cell rule should be present"));
    }

    /**
     * Standard behaviour – verifies that the CSS block contains all expected fragments.
     */
    @Test
    void printCSS_writesExpectedCssFragments() {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        String dummyRef = "/any";
        // WHEN
        servlet.printCSS(dummyRef, pw);
        pw.flush();
        // THEN
        String output = sw.toString();
        String expected = expectedCssBlock();
        // Basic structural checks
        assertTrue(output.startsWith("  <STYLE TYPE=\"text/css\">"), "CSS should start with a STYLE tag");
        assertTrue(output.endsWith("  </STYLE>\r\n"), "CSS should end with a closing STYLE tag");
        // Verify that the whole output matches the canonical block
        assertEquals(expected, output, "Full CSS output should match the expected block");
    }

    @ParameterizedTest(name = "printCSS with {1}")
    @MethodSource("localRefProvider")
    void printCSS_ignoresLocalRef(String localRef, String description) {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // WHEN
        servlet.printCSS(localRef, pw);
        pw.flush();
        // THEN
        assertEquals(expectedCssBlock(), sw.toString(), "CSS output must be independent of the localRef argument");
    }

    @Test
    void printCSS_nullWriter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> servlet.printCSS("any", null), "Passing a null PrintWriter must result in NPE");
    }

    @Test
    void printCSS_writerRemainsUsable() {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // WHEN
        servlet.printCSS("any", pw);
        // write additional text after the CSS block
        pw.print("DONE");
        pw.flush();
        // THEN
        String output = sw.toString();
        assertTrue(output.endsWith("DONE"), "PrintWriter must stay usable after printCSS – extra text should be appended");
        assertTrue(output.contains(expectedCssBlock()), "The CSS block must still be present before the extra text");
    }

    @Test
    void printCSS_multipleInvocationsProduceConsecutiveBlocks() {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // WHEN
        servlet.printCSS("ref1", pw);
        servlet.printCSS("ref2", pw);
        pw.flush();
        // THEN
        String output = sw.toString();
        String expected = expectedCssBlock() + expectedCssBlock();
        assertEquals(expected, output, "Two consecutive calls must produce two CSS blocks back‑to‑back");
    }

    @Test
    void printCSS_writerThrowsRuntimeException_propagates() {
        PrintWriter faulty = new FaultyPrintWriter();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> servlet.printCSS("any", faulty), "RuntimeException from writer must propagate");
        assertEquals("forced failure", ex.getMessage());
    }

    @Test
    void printCSS_autoFlushPrintWriterWorks() {
        // GIVEN
        StringWriter sw = new StringWriter();
        // autoFlush = true
        PrintWriter autoFlushPw = new PrintWriter(sw, true);
        // WHEN
        servlet.printCSS("autoFlush", autoFlushPw);
        // No explicit flush needed – autoFlush should have written everything
        String output = sw.toString();
        // THEN
        assertEquals(expectedCssBlock(), output, "Auto‑flushing PrintWriter must receive the full CSS output");
    }

    @Test
    void printCSS_writerThrowsError_propagates() {
        PrintWriter errorPw = new ErrorThrowingPrintWriter();
        AssertionError err = assertThrows(AssertionError.class, () -> servlet.printCSS("any", errorPw), "Error thrown by writer must propagate");
        assertEquals("forced error", err.getMessage());
    }
}