package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

class HTMLLayoutBase_getFileFooter_Test {

    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of HTMLLayoutBase for testing.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the default converters are irrelevant for this test.
                return new HashMap<>();
            }

            @Override
            public String doLayout(Object event) {
                // For the purpose of these tests the layout of an event is irrelevant.
                // Return an empty string to satisfy the abstract contract.
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    @Test
    void getFileFooter_returnsExpectedHtmlFooter() {
        // WHEN
        String footer = layout.getFileFooter();
        // THEN
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals(expected, footer, "The file footer should consist of a line separator followed by the closing HTML tags.");
    }

    @Test
    @DisplayName("Two consecutive calls return equal content (idempotent)")
    void getFileFooter_isIdempotent() {
        String first = layout.getFileFooter();
        String second = layout.getFileFooter();
        assertEquals(first, second, "Repeated calls must return the same string content.");
    }

    @Test
    @DisplayName("Two consecutive calls return distinct String objects")
    void getFileFooter_returnsDistinctObjects() {
        String first = layout.getFileFooter();
        String second = layout.getFileFooter();
        assertNotSame(first, second, "Each invocation should create a new String instance (no caching).");
    }

    @Test
    @DisplayName("Footer length matches expected length")
    void getFileFooter_hasCorrectLength() {
        String footer = layout.getFileFooter();
        int expectedLength = CoreConstants.LINE_SEPARATOR.length() + "</body></html>".length();
        assertEquals(expectedLength, footer.length(), "Footer length should equal line separator length plus the literal footer markup length.");
    }

    @Test
    @DisplayName("Footer starts with line separator and ends with </html>")
    void getFileFooter_startsAndEndsCorrectly() {
        String footer = layout.getFileFooter();
        assertTrue(footer.startsWith(CoreConstants.LINE_SEPARATOR), "Footer must start with the system line separator.");
        assertTrue(footer.endsWith("</html>"), "Footer must end with the closing </html> tag.");
    }

    @Test
    @DisplayName("Changing title, pattern or cssBuilder does not affect the footer")
    void getFileFooter_ignoresOtherFields() {
        // Manipulate mutable fields
        layout.setTitle("My Custom Title");
        layout.setPattern("%msg");
        // CssBuilder is abstract; we simply set it to null for the test.
        layout.setCssBuilder(null);
        String footer = layout.getFileFooter();
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals(expected, footer, "Footer must be independent of title, pattern, or cssBuilder values.");
    }

    @Test
    @DisplayName("Calling start() does not change the footer")
    void getFileFooter_afterStartRemainsConstant() {
        // may modify internal counters, but should not affect footer
        layout.start();
        String footer = layout.getFileFooter();
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals(expected, footer, "Footer must remain constant after invoking start().");
    }

    @Test
    @DisplayName("Setting title and cssBuilder to null does not affect the footer")
    void getFileFooter_withNullFields() {
        layout.setTitle(null);
        layout.setCssBuilder(null);
        String footer = layout.getFileFooter();
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals(expected, footer, "Footer must be the same constant even when title and cssBuilder are null.");
    }

    @Test
    @DisplayName("Calling getFileHeader() before getFileFooter() does not change the footer")
    void getFileFooter_afterHeaderInvocation() {
        // getFileHeader may modify internal state; we only care that footer stays the same.
        try {
            // ignore result – could be null if not started
            layout.getFileHeader();
        } catch (Exception e) {
            // Defensive: the method should not throw; if it does, fail the test.
            fail("getFileHeader() threw an unexpected exception: " + e);
        }
        String footer = layout.getFileFooter();
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals(expected, footer, "Footer must remain unchanged after getFileHeader() is called.");
    }

    @Test
    @DisplayName("Concurrent invocations from multiple threads return identical footers")
    void getFileFooter_concurrentAccess() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(layout::getFileFooter);
        }
        // Use a latch to increase the chance of true parallel execution
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        for (Callable<String> task : tasks) {
            futures.add(executor.submit(() -> {
                // wait until all threads are ready
                startLatch.await();
                return task.call();
            }));
        }
        // Release all threads at once
        startLatch.countDown();
        // Collect results
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        for (Future<String> future : futures) {
            // rethrows any exception
            String result = future.get();
            assertEquals(expected, result, "All concurrent calls must return the exact same footer string.");
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not shut down in a timely manner.");
    }
}
