package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getFileFooter_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Mocked CssBuilder – its behaviour is irrelevant for the footer tests.
     */
    @Mock
    private CssBuilder mockedCssBuilder;

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for the footer test.
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are required for this test.
            return new HashMap<>();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh layout for each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in larger suites.
        layout = null;
    }

    @Test
    void getFileFooter_returnsLineSeparatorFollowedByHtmlClosingTags() {
        // GIVEN
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        // WHEN
        String actual = layout.getFileFooter();
        // THEN
        assertEquals(expected, actual, "The file footer should consist of a line separator followed by </body></html>");
    }

    @Test
    void getFileFooter_isIdempotent() {
        // GIVEN
        String firstCall = layout.getFileFooter();
        // WHEN
        String secondCall = layout.getFileFooter();
        // THEN
        assertEquals(firstCall, secondCall, "Calling getFileFooter multiple times should return the same string");
    }

    @Test
    void getFileFooter_startsWithPlatformLineSeparator() {
        // WHEN
        String footer = layout.getFileFooter();
        // THEN
        assertTrue(footer.startsWith(System.lineSeparator()), "Footer must start with the platform specific line separator");
    }

    @Test
    void getFileFooter_hasExactLength() {
        // WHEN
        String footer = layout.getFileFooter();
        // THEN
        int expectedLength = System.lineSeparator().length() + "</body></html>".length();
        assertEquals(expectedLength, footer.length(), "Footer length should equal line separator length plus 13 characters for </body></html>");
    }

    @Test
    void getFileFooter_isIdempotent_valueEquality() {
        // GIVEN
        String firstCall = layout.getFileFooter();
        // WHEN
        String secondCall = layout.getFileFooter();
        // THEN
        assertEquals(firstCall, secondCall, "Calling getFileFooter multiple times should return the same string value");
    }

    @Test
    void getFileFooter_isIdempotent_referenceInequality() {
        // GIVEN
        String firstCall = layout.getFileFooter();
        // WHEN
        String secondCall = layout.getFileFooter();
        // THEN
        assertNotSame(firstCall, secondCall, "Two consecutive calls should return different String objects (new StringBuilder each time)");
    }

    @Test
    void getFileFooter_ignoresCustomTitlePatternAndCssBuilder() {
        // SET custom mutable fields
        layout.setTitle("My Custom Title");
        layout.setPattern("%msg%n");
        layout.setCssBuilder(mockedCssBuilder);
        // EXPECTED footer must stay unchanged
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        // WHEN
        String actual = layout.getFileFooter();
        // THEN
        assertEquals(expected, actual, "Footer must remain unchanged regardless of title, pattern, or cssBuilder modifications");
    }

    @Test
    void getFileFooter_unchangedAfterStart() {
        // GIVEN: call start() which may modify internal counters
        layout.start();
        // EXPECTED footer remains constant
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        // WHEN
        String actual = layout.getFileFooter();
        // THEN
        assertEquals(expected, actual, "Footer must stay identical after invoking start()");
    }

    @Test
    void getFileFooter_concurrentCallsReturnIdenticalResult() throws Exception {
        // Number of concurrent invocations
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<String>> futures = new ArrayList<>();
        // Submit tasks that call getFileFooter()
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> layout.getFileFooter()));
        }
        // Gather results
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        for (Future<String> f : futures) {
            String result = f.get(2, TimeUnit.SECONDS);
            assertEquals(expected, result, "All concurrent calls must return the exact expected footer string");
        }
        executor.shutdownNow();
    }
}
