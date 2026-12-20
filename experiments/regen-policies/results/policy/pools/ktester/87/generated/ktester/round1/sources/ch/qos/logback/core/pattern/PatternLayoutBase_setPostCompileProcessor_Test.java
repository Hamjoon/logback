package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_setPostCompileProcessor_Test {

    private TestPatternLayoutBase layout;

    /**
     * Concrete test implementation of the abstract {@link PatternLayoutBase}.
     */
    private static class TestPatternLayoutBase extends PatternLayoutBase<Object> {

        /**
         * Expose the protected field for verification.
         */
        protected PostCompileProcessor<Object> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }

        /**
         * Minimal implementation required by the abstract contract.
         */
        @Override
        public java.util.Map<String, String> getDefaultConverterMap() {
            return java.util.Collections.emptyMap();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public String doLayout(Object event) {
            // The concrete layout is not relevant for the tests that focus on the
            // post‑compile processor handling, so we simply return null.
            return null;
        }

        /**
         * The remaining abstract methods from {@link LayoutBase} are given
         * default (no‑op) implementations because they are not relevant for
         * the current test scenario.
         */
        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /**
     * Dummy implementation of {@link PostCompileProcessor} used for verification.
     */
    private static class DummyPostCompileProcessor implements PostCompileProcessor<Object> {

        @Override
        public void process(Context context, Converter<Object> converter) {
            // No behaviour required for the current tests.
        }
    }

    /**
     * Another dummy implementation to test replacement semantics.
     */
    private static class AnotherDummyPostCompileProcessor implements PostCompileProcessor<Object> {

        @Override
        public void process(Context context, Converter<Object> converter) {
            // No behaviour required for the current tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestPatternLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in larger test suites.
        layout = null;
    }

    @Test
    void setPostCompileProcessor_assignsProcessor() {
        // GIVEN
        @SuppressWarnings("unchecked")
        PostCompileProcessor<Object> mockProcessor = mock(PostCompileProcessor.class);
        // pre‑condition: the processor should be null before setting
        assertNull(layout.getPostCompileProcessor(), "postCompileProcessor must be null before the setter is invoked");
        // WHEN
        layout.setPostCompileProcessor(mockProcessor);
        // THEN
        assertSame(mockProcessor, layout.getPostCompileProcessor(), "postCompileProcessor should be the same instance that was passed to the setter");
    }

    @Test
    void setPostCompileProcessor_allowsNull() {
        // GIVEN
        // set a non‑null processor first
        @SuppressWarnings("unchecked")
        PostCompileProcessor<Object> first = mock(PostCompileProcessor.class);
        layout.setPostCompileProcessor(first);
        assertNotNull(layout.getPostCompileProcessor(), "pre‑condition failed – processor should be set");
        // WHEN
        layout.setPostCompileProcessor(null);
        // THEN
        assertNull(layout.getPostCompileProcessor(), "setter should accept null and clear the stored processor");
    }

    @Test
    void setPostCompileProcessor_replacesExistingProcessor() {
        // GIVEN
        DummyPostCompileProcessor first = new DummyPostCompileProcessor();
        AnotherDummyPostCompileProcessor second = new AnotherDummyPostCompileProcessor();
        layout.setPostCompileProcessor(first);
        assertSame(first, layout.getPostCompileProcessor(), "pre‑condition: first processor should be stored");
        // WHEN
        layout.setPostCompileProcessor(second);
        // THEN
        assertSame(second, layout.getPostCompileProcessor(), "the second processor should replace the first one");
    }

    @Test
    void setPostCompileProcessor_doesNotAffectOtherFields() {
        // GIVEN
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // Ensure default values are as expected before the call
        assertNull(layout.getPattern(), "pattern should be null by default");
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader should be false by default");
        // WHEN
        layout.setPostCompileProcessor(processor);
        // THEN
        assertNull(layout.getPattern(), "pattern must remain null after setting postCompileProcessor");
        assertFalse(layout.isOutputPatternAsHeader(), "outputPatternAsHeader must remain false after setting postCompileProcessor");
    }

    @Test
    void setPostCompileProcessor_preservesPreSetPattern() {
        // GIVEN
        String preSetPattern = "%msg";
        layout.setPattern(preSetPattern);
        assertEquals(preSetPattern, layout.getPattern(), "pre‑condition: pattern should be set to the test value");
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // WHEN
        layout.setPostCompileProcessor(processor);
        // THEN
        assertEquals(preSetPattern, layout.getPattern(), "pattern must stay unchanged after setting postCompileProcessor");
    }

    @Test
    void setPostCompileProcessor_preservesOutputPatternAsHeaderFlag() {
        // GIVEN
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "pre‑condition: outputPatternAsHeader should be true");
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // WHEN
        layout.setPostCompileProcessor(processor);
        // THEN
        assertTrue(layout.isOutputPatternAsHeader(), "outputPatternAsHeader must stay true after setting postCompileProcessor");
    }

    @Test
    void setPostCompileProcessor_preservesInstanceConverterMap() {
        // GIVEN
        Map<String, String> customMap = new HashMap<>();
        customMap.put("KEY", "VALUE");
        layout.getInstanceConverterMap().putAll(customMap);
        assertEquals("VALUE", layout.getInstanceConverterMap().get("KEY"), "pre‑condition: instanceConverterMap must contain the test entry");
        DummyPostCompileProcessor processor = new DummyPostCompileProcessor();
        // WHEN
        layout.setPostCompileProcessor(processor);
        // THEN
        assertEquals("VALUE", layout.getInstanceConverterMap().get("KEY"), "instanceConverterMap must retain its entries after setting postCompileProcessor");
        assertEquals(1, layout.getInstanceConverterMap().size(), "instanceConverterMap size must remain unchanged");
    }
}
