package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.ParameterizedTest;
import ch.qos.logback.core.CoreConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printCSS_Test {

    /**
     * Concrete instance of the abstract servlet used for testing.
     */
    private ViewStatusMessagesServletBase servletUnderTest;

    /**
     * Simple {@link Writer} implementation that counts how many times
     * {@code write(String)} (the method used by {@link PrintWriter#append(CharSequence)})
     * is invoked and forwards everything to an internal {@link StringWriter}.
     */
    private static class CountingWriter extends Writer {

        private final StringWriter delegate = new StringWriter();

        private int appendCount = 0;

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            delegate.write(cbuf, off, len);
        }

        @Override
        public void write(int c) throws IOException {
            delegate.write(c);
        }

        @Override
        public void write(String str) throws IOException {
            appendCount++;
            delegate.write(str);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        int getAppendCount() {
            return appendCount;
        }

        String getContent() {
            return delegate.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass; the abstract methods are irrelevant
        // for the printCSS test, so they can return simple stub values.
        servletUnderTest = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "stub title";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // not used in this test
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        servletUnderTest = null;
    }

    /**
     * Helper that builds the exact CSS string the method is expected to write.
     * It uses the same constants as the implementation, making the test robust
     * against platform‑specific line separators.
     */
    private String buildExpectedCss() {
        StringBuilder sb = new StringBuilder();
        sb.append("  <STYLE TYPE=\"text/css\">\r\n");
        sb.append("    .warn  { font-weight: bold; color: #FF6600;} \r\n");
        sb.append("    .error { font-weight: bold; color: #CC0000;} \r\n");
        sb.append("    table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }\r\n");
        sb.append("    tr.even { background: #FFFFFF; }\r\n");
        sb.append("    tr.odd  { background: #EAEAEA; }\r\n");
        sb.append("    td { padding-right: 1ex; padding-left: 1ex; border-right: 2px solid #AAA; }\r\n");
        sb.append("    td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }");
        sb.append(CoreConstants.LINE_SEPARATOR);
        sb.append("  td.level { text-align: right; }");
        sb.append(CoreConstants.LINE_SEPARATOR);
        sb.append("    tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }");
        sb.append(CoreConstants.LINE_SEPARATOR);
        sb.append("  td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}");
        sb.append(CoreConstants.LINE_SEPARATOR);
        sb.append("  </STYLE>\r\n");
        return sb.toString();
    }

    private static Stream<Arguments> provideNormalLocalRefs() {
        return Stream.of(// empty string
        Arguments.of("anyString"), // whitespace only
        Arguments.of(""), // Unicode snowman + emoji
        Arguments.of("   "), Arguments.of("\u2603\uD83D\uDE00"));
    }

    @Test
    void testPrintCSSGeneratesExpectedCss() {
        // GIVEN
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        String dummyContextPath = "/dummy";
        // WHEN
        servletUnderTest.printCSS(dummyContextPath, printWriter);
        // Ensure everything is flushed to the underlying StringWriter
        printWriter.flush();
        String cssOutput = stringWriter.toString();
        // THEN – verify that the generated CSS contains the expected fragments.
        assertTrue(cssOutput.contains("<STYLE TYPE=\"text/css\">"), "CSS should start with a STYLE tag");
        assertTrue(cssOutput.contains(".warn  { font-weight: bold; color: #FF6600;}"), "Warning style should be present");
        assertTrue(cssOutput.contains(".error { font-weight: bold; color: #CC0000;}"), "Error style should be present");
        assertTrue(cssOutput.contains("tr.even { background: #FFFFFF; }"), "Even row style should be present");
        assertTrue(cssOutput.contains("tr.odd  { background: #EAEAEA; }"), "Odd row style should be present");
        assertTrue(cssOutput.contains("td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }"), "Date cell style should be present");
        assertTrue(cssOutput.contains("td.level { text-align: right; }"), "Level cell style should be present");
        assertTrue(cssOutput.contains("tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }"), "Header row style should be present");
        assertTrue(cssOutput.contains("td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}"), "Exception cell style should be present");
        assertTrue(cssOutput.endsWith("  </STYLE>\r\n"), "CSS should end with closing STYLE tag and CRLF");
    }

    @ParameterizedTest(name = "[{index}] localRef=''{0}''")
    @MethodSource("provideNormalLocalRefs")
    @DisplayName("Normal execution – valid parameters")
    void testPrintCSSNormalExecution(String localRef) {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // WHEN
        servletUnderTest.printCSS(localRef, pw);
        pw.flush();
        // THEN
        String actual = sw.toString();
        String expected = buildExpectedCss();
        assertEquals(expected, actual, "The generated CSS must match the expected markup exactly");
    }

    @Test
    @DisplayName("Exception handling – null PrintWriter")
    void testPrintCSSNullPrintWriter() {
        assertThrows(NullPointerException.class, () -> servletUnderTest.printCSS("anyString", null), "Calling printCSS with a null PrintWriter must throw NullPointerException");
    }

    @Test
    @DisplayName("Buffer preservation when writer already contains data")
    void testPrintCSSAppendsToExistingBuffer() {
        // GIVEN
        StringWriter sw = new StringWriter();
        sw.write("HEADER\n");
        PrintWriter pw = new PrintWriter(sw);
        // WHEN
        servletUnderTest.printCSS("preExisting", pw);
        pw.flush();
        // THEN
        String expected = "HEADER\n" + buildExpectedCss();
        assertEquals(expected, sw.toString(), "Existing content must be preserved and CSS appended");
    }

    @Test
    @DisplayName("Handling of closed PrintWriter")
    void testPrintCSSClosedPrintWriter() {
        // GIVEN
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        // close before invoking the method
        pw.close();
        // WHEN / THEN – no exception must be thrown
        assertDoesNotThrow(() -> servletUnderTest.printCSS("any", pw), "Calling printCSS on a closed PrintWriter must not throw");
        // The underlying StringWriter remains unchanged because the closed
        // PrintWriter silently discards further writes.
        assertEquals("", sw.toString(), "Closed PrintWriter should not modify the underlying buffer");
    }

    @Test
    @DisplayName("Append call count verification using custom PrintWriter")
    void testPrintCSSAppendCallCount() {
        // GIVEN
        CountingWriter countingWriter = new CountingWriter();
        PrintWriter pw = new PrintWriter(countingWriter);
        // WHEN
        servletUnderTest.printCSS("any", pw);
        pw.flush();
        // THEN
        assertEquals(16, countingWriter.getAppendCount(), "printCSS must invoke output.append exactly 16 times");
        assertEquals(buildExpectedCss(), countingWriter.getContent(), "The final content written by CountingWriter must match the expected CSS");
    }

    @Test
    @DisplayName("Exception propagation from PrintWriter")
    void testPrintCSSWriterThrowsRuntimeException() {
        // GIVEN
        PrintWriter throwingWriter = new PrintWriter(new StringWriter()) {

            @Override
            public PrintWriter append(CharSequence csq) {
                throw new IllegalStateException("forced");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> servletUnderTest.printCSS("anyString", throwingWriter), "Runtime exceptions from the writer must propagate");
        assertEquals("forced", ex.getMessage());
    }
}
