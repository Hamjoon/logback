package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPresentationHeaderPrefix_Test {

    private PatternLayoutBase<Object> layoutUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        // The anonymous subclass simply forwards the abstract methods to the
        // fields defined in PatternLayoutBase.
        layoutUnderTest = new PatternLayoutBase<Object>() {

            @Override
            public Map<String, String> getDefaultConverterMap() {
                return new HashMap<>();
            }

            @Override
            public Map<String, String> getEffectiveConverterMap() {
                // For the purpose of this test the effective map can be the default one
                return getDefaultConverterMap();
            }

            @Override
            public Map<String, String> getInstanceConverterMap() {
                // Return the instance map defined in the base class
                return instanceConverterMap;
            }

            @Override
            public String getPattern() {
                // Return the pattern field from the base class
                return pattern;
            }

            // Required abstract method from Layout (via PatternLayoutBase)
            @Override
            public String doLayout(Object event) {
                // Minimal implementation – not used in these tests
                return "";
            }
        };
    }

    /**
     * Supplies the boolean flag indicating whether the layout instance should be
     * mutated before the assertion.
     */
    private static Stream<Arguments> mutationProvider() {
        return Stream.of(// default state
        Arguments.of(false), // after mutating internal fields
        Arguments.of(true));
    }

    @Test
    void getPresentationHeaderPrefix_shouldReturnEmptyString() {
        // GIVEN – layoutUnderTest is already instantiated in @BeforeEach
        // WHEN
        String prefix = layoutUnderTest.getPresentationHeaderPrefix();
        // THEN
        assertEquals(CoreConstants.EMPTY_STRING, prefix, "PatternLayoutBase#getPresentationHeaderPrefix should return CoreConstants.EMPTY_STRING");
    }

    /**
     * Parameterized test that verifies {@code getPresentationHeaderPrefix()}
     * always returns {@link CoreConstants#EMPTY_STRING}, regardless of the
     * internal state of the {@link PatternLayoutBase} instance.
     *
     * @param mutate if {@code true}, the test mutates several internal fields
     *               before invoking the method under test.
     */
    @ParameterizedTest(name = "[{index}] mutate={0}")
    @MethodSource("mutationProvider")
    void getPresentationHeaderPrefix_shouldAlwaysReturnEmptyString(boolean mutate) {
        // GIVEN – a freshly created PatternLayoutBase instance (set up in @BeforeEach)
        if (mutate) {
            // Mutate a subset of internal state to prove the method is independent
            layoutUnderTest.setPattern("%d %-5level %logger - %msg%n");
            layoutUnderTest.setOutputPatternAsHeader(true);
            layoutUnderTest.getInstanceConverterMap().put("customKey", "customValue");
        }
        // WHEN
        String prefix = layoutUnderTest.getPresentationHeaderPrefix();
        // THEN
        assertEquals(CoreConstants.EMPTY_STRING, prefix, "PatternLayoutBase#getPresentationHeaderPrefix should always return CoreConstants.EMPTY_STRING");
    }

    // delegates to the parameterized version.
    @Test
    void getPresentationHeaderPrefix_shouldReturnEmptyString_directCall() {
        // GIVEN – layoutUnderTest is already instantiated in @BeforeEach
        // WHEN
        String prefix = layoutUnderTest.getPresentationHeaderPrefix();
        // THEN
        assertEquals(CoreConstants.EMPTY_STRING, prefix, "PatternLayoutBase#getPresentationHeaderPrefix should return CoreConstants.EMPTY_STRING");
    }
}
