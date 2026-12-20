package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeaderPrefix_Test {

    /**
     * Supplies the different state‑variation scenarios required by the JSON test cases.
     */
    private static Stream<Arguments> stateVariationProvider() {
        // Helper to create a fresh concrete subclass for each scenario
        Consumer<PatternLayoutBase<String>> noOp = l -> {
            /* nothing */
        };
        // 1. Default instance – no modifications
        Consumer<PatternLayoutBase<String>> defaultInstance = noOp;
        // 2. After setting a non‑null pattern
        Consumer<PatternLayoutBase<String>> withPattern = l -> l.setPattern("%msg%n");
        // 3. After enabling outputPatternAsHeader flag
        Consumer<PatternLayoutBase<String>> withOutputPatternFlag = l -> l.setOutputPatternAsHeader(true);
        // 4. After populating the instanceConverterMap with a custom entry
        Consumer<PatternLayoutBase<String>> withInstanceMap = l -> l.getInstanceConverterMap().put("custom", "value");
        // 5. After invoking start() (requires a Context to avoid NPE)
        Consumer<PatternLayoutBase<String>> afterStart = l -> {
            Context ctx = new ContextBase();
            l.setContext(ctx);
            // start() may rely on a pattern; set a simple one to be safe
            l.setPattern("%msg");
            l.start();
        };
        // 6. After setting a dummy PostCompileProcessor
        Consumer<PatternLayoutBase<String>> withPostCompileProcessor = l -> {
            @SuppressWarnings("unchecked")
            PostCompileProcessor<String> mockProcessor = mock(PostCompileProcessor.class);
            l.setPostCompileProcessor(mockProcessor);
        };
        // Build arguments: (stateSetup, freshLayout, description)
        return Stream.of(Arguments.of(defaultInstance, newConcreteLayout(), "default instance"), Arguments.of(withPattern, newConcreteLayout(), "setting a non‑null pattern"), Arguments.of(withOutputPatternFlag, newConcreteLayout(), "enabling outputPatternAsHeader flag"), Arguments.of(withInstanceMap, newConcreteLayout(), "populating instanceConverterMap with a custom entry"), Arguments.of(afterStart, newConcreteLayout(), "invoking start()"), Arguments.of(withPostCompileProcessor, newConcreteLayout(), "setting a dummy PostCompileProcessor"));
    }

    /**
     * Factory method that creates a fresh concrete subclass of {@link PatternLayoutBase}.
     * Each test scenario receives its own instance to avoid cross‑test contamination.
     */
    private static PatternLayoutBase<String> newConcreteLayout() {
        return new PatternLayoutBase<String>() {

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // The concrete implementation is irrelevant for these tests.
                return new HashMap<>();
            }

            @Override
            public String doLayout(String event) {
                // Simple stub implementation – the actual layout content is not needed for the tests.
                return "";
            }
        };
    }

    /**
     * Verify that the default implementation of {@code getPresentationHeaderPrefix()}
     * returns {@link CoreConstants#EMPTY_STRING}.
     */
    @Test
    void getPresentationHeaderPrefix_returnsEmptyString() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase.
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // The concrete implementation is irrelevant for this test.
                return new HashMap<>();
            }

            @Override
            public String doLayout(String event) {
                // Stub implementation.
                return "";
            }
        };
        // The method under test should return CoreConstants.EMPTY_STRING.
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix(), "PatternLayoutBase#getPresentationHeaderPrefix should return an empty string");
    }

    /**
     * Parameterized test that exercises a variety of state changes on a concrete
     * {@code PatternLayoutBase} subclass. After each mutation the method under test
     * must still return {@link CoreConstants#EMPTY_STRING}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stateVariationProvider")
    @DisplayName("State variations – getPresentationHeaderPrefix() must stay empty")
    void getPresentationHeaderPrefix_stateVariations(Consumer<PatternLayoutBase<String>> stateSetup, PatternLayoutBase<String> layout, String description) {
        // Apply the state‑specific configuration
        stateSetup.accept(layout);
        // The method under test should always return an empty string
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix(), "After " + description + ", getPresentationHeaderPrefix() must still return empty string");
    }
}
