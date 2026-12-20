package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintWriter;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printHeader_Test {

    /**
     * Instance of a concrete subclass used for exercising the protected method.
     */
    private ViewStatusMessagesServletBase servlet;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass providing dummy implementations for the
        // abstract methods. The implementations are irrelevant for the printHeader test.
        servlet = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                return "dummy title";
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // not used in printHeader
                return null;
            }

            @Override
            String abbreviatedOrigin(Status s) {
                return null;
            }

            @Override
            String statusLevelAsString(Status s) {
                return null;
            }

            @Override
            public void printCSS(String localRef, PrintWriter output) {
                // no‑op for this test
            }

            @Override
            public void printList(StringBuilder buf, StatusManager sm) {
                // no‑op for this test
            }

            @Override
            protected void service(HttpServletRequest req, HttpServletResponse resp) {
                // no‑op for this test
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        servlet = null;
    }

    /**
     * Supplies test arguments for {@link #printHeader_appendsExpectedHtml}.
     */
    private static Stream<Arguments> provideHeaderScenarios() {
        String header = "" + "  <tr class=\"header\">\r\n" + "    <th>Date </th>\r\n" + "    <th>Level</th>\r\n" + "    <th>Origin</th>\r\n" + "    <th>Message</th>\r\n" + "  </tr>\r\n";
        return Stream.of(// fresh StringBuilder
        arguments(new StringBuilder(), header, "When a fresh StringBuilder is supplied, printHeader should append exactly the predefined HTML header rows."), // StringBuilder with existing prefix
        arguments(new StringBuilder("prefix-"), "prefix-" + header, "When the StringBuilder already contains data, printHeader should append the header after the existing content without altering it."));
    }

    /**
     * Verifies that {@code printHeader} appends exactly the expected HTML fragment.
     */
    @Test
    void printHeader_appendsCorrectHtml() {
        // GIVEN
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printHeader(buf);
        // THEN
        String expected = "" + "  <tr class=\"header\">\r\n" + "    <th>Date </th>\r\n" + "    <th>Level</th>\r\n" + "    <th>Origin</th>\r\n" + "    <th>Message</th>\r\n" + "  </tr>\r\n";
        assertEquals(expected, buf.toString(), "printHeader should produce the exact HTML header fragment");
    }

    /**
     * Ensures that successive calls to {@code printHeader} concatenate the header
     * rather than overwriting previous content.
     */
    @Test
    void printHeader_multipleInvocations_append() {
        // GIVEN
        StringBuilder buf = new StringBuilder();
        // WHEN
        servlet.printHeader(buf);
        // second call
        servlet.printHeader(buf);
        // THEN
        String singleHeader = "" + "  <tr class=\"header\">\r\n" + "    <th>Date </th>\r\n" + "    <th>Level</th>\r\n" + "    <th>Origin</th>\r\n" + "    <th>Message</th>\r\n" + "  </tr>\r\n";
        String expected = singleHeader + singleHeader;
        assertEquals(expected, buf.toString(), "Each invocation should append another header fragment");
    }

    /**
     * Confirms that passing a {@code null} {@link StringBuilder} results in a
     * {@link NullPointerException}. The method does not perform a null‑check,
     * so the NPE is the natural outcome.
     */
    @Test
    void printHeader_nullStringBuilder_throwsNPE() {
        // GIVEN
        StringBuilder nullBuf = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.printHeader(nullBuf));
    }

    /**
     * Parameterized test covering the "Normal behavior" group.
     *
     * Two scenarios are verified:
     * 1. An empty {@link StringBuilder} receives exactly the header HTML.
     * 2. A {@link StringBuilder} that already contains data (e.g., a prefix) retains the
     *    original content and appends the header after it.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideHeaderScenarios")
    void printHeader_appendsExpectedHtml(StringBuilder initialBuf, String expected, String description) {
        // WHEN
        servlet.printHeader(initialBuf);
        // THEN
        assertEquals(expected, initialBuf.toString(), description);
    }
}
