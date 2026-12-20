package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getPresentationFooter_Test {

    /**
     * Concrete instance of the abstract class used for testing.
     */
    private HTMLLayoutBase<String> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass providing the abstract methods.
        layout = new HTMLLayoutBase<String>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The footer does not depend on converters, so an empty map is sufficient.
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(String event) {
                // For the purpose of these tests the actual layout of an event is irrelevant.
                // Returning an empty string satisfies the abstract contract.
                return "";
            }
        };
        // The layout does not need to be started for this particular method,
        // but calling start() mirrors typical usage and ensures internal state
        // is consistent if future changes add start‑related logic.
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        layout = null;
    }

    @Test
    void getPresentationFooter_returnsClosingTableTag() {
        // GIVEN – layout is already instantiated in @BeforeEach
        // WHEN
        String footer = layout.getPresentationFooter();
        // THEN
        Assertions.assertNotNull(footer, "Footer string should not be null");
        Assertions.assertEquals("</table>", footer, "Footer should consist of the closing table tag");
    }

    @Test
    void getPresentationFooter_isIdempotent() {
        // Call the method twice and verify the result is unchanged.
        String first = layout.getPresentationFooter();
        String second = layout.getPresentationFooter();
        Assertions.assertEquals(first, second, "Repeated calls must return the same string content");
        Assertions.assertEquals("</table>", first, "Content must be the closing table tag");
    }

    @Test
    void getPresentationFooter_ignoresTitleAndPatternChanges() {
        // Mutate optional fields that are unrelated to the footer.
        layout.setTitle("Custom Title");
        layout.setPattern("%msg%n");
        String footer = layout.getPresentationFooter();
        Assertions.assertEquals("</table>", footer, "Footer must remain constant after setting title/pattern");
    }

    @Test
    void getPresentationFooter_afterExplicitStart() {
        // Explicitly call start again (the layout is already started in @BeforeEach).
        layout.start();
        String footer = layout.getPresentationFooter();
        Assertions.assertEquals("</table>", footer, "Footer must stay constant after a second start()");
    }

    @Test
    void getPresentationFooter_returnsDistinctStringObjects() {
        // Verify that each invocation creates a new String instance.
        String first = layout.getPresentationFooter();
        String second = layout.getPresentationFooter();
        Assertions.assertEquals(first, second, "String contents must be equal");
        Assertions.assertNotSame(first, second, "Each call should produce a distinct String object");
    }

    @Test
    void getPresentationFooter_concurrentCallsAllReturnCorrectValue() throws Exception {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<String> task = layout::getPresentationFooter;
            // Submit many tasks concurrently.
            var futures = IntStream.range(0, threadCount).mapToObj(i -> executor.submit(task)).toList();
            // Verify every result.
            for (Future<String> f : futures) {
                Assertions.assertEquals("</table>", f.get(), "Each concurrent call must return the exact closing table tag");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void getPresentationFooter_ignoresManipulatedCounter() throws Exception {
        // Use reflection to set the private 'counter' field to a large value.
        Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        counterField.setLong(layout, 1_000_000L);
        // The method should still return the constant footer.
        String footer = layout.getPresentationFooter();
        Assertions.assertEquals("</table>", footer, "Footer must be independent of the internal counter value");
    }

    @Test
    void getPresentationFooter_afterHeaderGeneration() {
        // Generate the HTML header first (method may affect internal state).
        String header = layout.getPresentationHeader();
        // Ensure header generation succeeded (basic sanity check).
        Assertions.assertNotNull(header, "Header should not be null");
        // Now call the footer method.
        String footer = layout.getPresentationFooter();
        Assertions.assertEquals("</table>", footer, "Footer must remain unchanged after calling getPresentationHeader()");
    }
}
