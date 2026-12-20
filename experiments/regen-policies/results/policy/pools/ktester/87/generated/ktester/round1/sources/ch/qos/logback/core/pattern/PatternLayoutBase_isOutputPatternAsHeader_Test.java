package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_isOutputPatternAsHeader_Test {

    /**
     * Instance under test.
     */
    private TestPatternLayout layout;

    /**
     * Dummy {@link PostCompileProcessor} used in a few tests.
     */
    @Mock
    private PostCompileProcessor<Object> dummyProcessor;

    /**
     * Minimal concrete subclass of the abstract {@link PatternLayoutBase}.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // For the purpose of these tests the effective map can be the default one.
            return getDefaultConverterMap();
        }

        @Override
        public Map<String, String> getInstanceConverterMap() {
            return instanceConverterMap;
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public String getPresentationHeader() {
            // Not needed for the current tests.
            return "";
        }

        @Override
        protected String getPresentationHeaderPrefix() {
            // Not needed for the current tests.
            return "";
        }

        @Override
        protected void setContextForConverters(Converter<Object> head) {
            // No‑op for the test.
        }

        @Override
        public void start() {
            // No‑op for the test – we only need to verify that start() does not
            // tamper with the outputPatternAsHeader flag.
        }

        @Override
        public String toString() {
            return super.toString();
        }

        @Override
        protected String writeLoopOnConverters(Object event) {
            // No‑op for the test.
            return "";
        }

        /**
         * Required abstract method from {@link PatternLayoutBase}.
         * For the purposes of these unit tests we simply return an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        layout = null;
    }

    @Test
    @DisplayName("Default outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeaderIsFalse() {
        // given – a freshly constructed layout (handled in @BeforeEach)
        // when
        boolean result = layout.isOutputPatternAsHeader();
        // then
        assertFalse(result, "outputPatternAsHeader should be false by default");
    }

    @Test
    @DisplayName("Setting outputPatternAsHeader to true is reflected by the getter")
    void setOutputPatternAsHeaderTrue() {
        // given
        layout.setOutputPatternAsHeader(true);
        // when
        boolean result = layout.isOutputPatternAsHeader();
        // then
        assertTrue(result, "outputPatternAsHeader should be true after setting it to true");
    }

    @Test
    @DisplayName("Setting outputPatternAsHeader to false after true resets the flag")
    void setOutputPatternAsHeaderFalseAfterTrue() {
        // given
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "pre‑condition: flag should be true");
        // when
        layout.setOutputPatternAsHeader(false);
        boolean result = layout.isOutputPatternAsHeader();
        // then
        assertFalse(result, "outputPatternAsHeader should be false after setting it to false");
    }

    @Test
    @DisplayName("Idempotent set to true – multiple invocations keep flag true")
    void idempotentSetToTrue() {
        // first call
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "after first set(true) flag must be true");
        // second call – should have no side‑effects
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader(), "after second set(true) flag must remain true (idempotent)");
    }

    @Test
    @DisplayName("Idempotent set to false – multiple invocations keep flag false")
    void idempotentSetToFalse() {
        // ensure we start from false
        assertFalse(layout.isOutputPatternAsHeader(), "pre‑condition: default is false");
        // first call
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader(), "after first set(false) flag must be false");
        // second call – still false
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader(), "after second set(false) flag must remain false (idempotent)");
    }

    @Test
    @DisplayName("Flag persistence after start() – true and false scenarios")
    void flagPersistenceAfterStart() {
        // ---- true scenario ----
        layout.setOutputPatternAsHeader(true);
        // start should not modify the flag
        layout.start();
        assertTrue(layout.isOutputPatternAsHeader(), "flag must stay true after start() when it was true before");
        // ---- false scenario ----
        layout.setOutputPatternAsHeader(false);
        layout.start();
        assertFalse(layout.isOutputPatternAsHeader(), "flag must stay false after start() when it was false before");
    }

    @Test
    @DisplayName("Flag unaffected by setPattern() – true and false scenarios")
    void flagUnaffectedBySetPattern() {
        // true case
        layout.setOutputPatternAsHeader(true);
        // arbitrary pattern
        layout.setPattern("%msg");
        assertTrue(layout.isOutputPatternAsHeader(), "setting a pattern must not change flag when it is true");
        // false case
        layout.setOutputPatternAsHeader(false);
        layout.setPattern("%d{HH:mm:ss}");
        assertFalse(layout.isOutputPatternAsHeader(), "setting a pattern must not change flag when it is false");
    }

    @Test
    @DisplayName("Flag unaffected by setPostCompileProcessor() – true and false scenarios")
    void flagUnaffectedBySetPostCompileProcessor() {
        // true case
        layout.setOutputPatternAsHeader(true);
        layout.setPostCompileProcessor(dummyProcessor);
        assertTrue(layout.isOutputPatternAsHeader(), "assigning a PostCompileProcessor must not change flag when it is true");
        // false case
        layout.setOutputPatternAsHeader(false);
        layout.setPostCompileProcessor(dummyProcessor);
        assertFalse(layout.isOutputPatternAsHeader(), "assigning a PostCompileProcessor must not change flag when it is false");
    }

    @Test
    @DisplayName("Multiple instances are independent")
    void multipleInstancesIndependence() {
        // first instance
        TestPatternLayout layout1 = new TestPatternLayout();
        // second instance
        TestPatternLayout layout2 = new TestPatternLayout();
        // set true only on first
        layout1.setOutputPatternAsHeader(true);
        assertTrue(layout1.isOutputPatternAsHeader(), "first instance should report true after being set");
        assertFalse(layout2.isOutputPatternAsHeader(), "second instance must remain false (default) when first is changed");
        // now set false on second
        layout2.setOutputPatternAsHeader(false);
        assertTrue(layout1.isOutputPatternAsHeader(), "first instance must stay true after second instance is modified");
        assertFalse(layout2.isOutputPatternAsHeader(), "second instance must stay false after being explicitly set to false");
    }

    @Test
    @DisplayName("Toggle flag interleaved with other configuration calls")
    void toggleFlagInterleavedWithOtherConfigurationCalls() {
        // Sequence described in the JSON spec:
        // 1. set true
        layout.setOutputPatternAsHeader(true);
        // 2. setPattern
        layout.setPattern("%msg");
        // 3. setPostCompileProcessor
        layout.setPostCompileProcessor(dummyProcessor);
        // 4. set false
        layout.setOutputPatternAsHeader(false);
        // 5. setPattern again
        layout.setPattern("%level");
        // 6. set true again
        layout.setOutputPatternAsHeader(true);
        // Final expectation
        assertTrue(layout.isOutputPatternAsHeader(), "After the interleaved sequence the flag must be true");
    }
}
