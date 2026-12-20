package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getConfiguratorHint_Test {

    private static Context mockContext;

    /**
     * Simple POJO used as a custom configurator hint in the tests.
     */
    private static final class DummyHint {

        private final String value;

        DummyHint(String value) {
            this.value = Objects.requireNonNull(value);
        }

        @Override
        public String toString() {
            return "DummyHint{" + "value='" + value + '\'' + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // MockitoExtension does not inject static @Mock fields, create the mock manually.
        mockContext = org.mockito.Mockito.mock(Context.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        mockContext = null;
    }

    /**
     * Supplies the different scenarios described in the JSON test cases.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>initialHint – hint that may have been set before the main operation (or {@code null}).</li>
     *   <li>newHint – the value passed to {@code setConfiguratorHint} in the test.</li>
     *   <li>expectedResult – what {@code getConfiguratorHint} should return after the call.</li>
     *   <li>description – a human‑readable description for the test name.</li>
     * </ul>
     */
    private static Stream<Arguments> provideConfiguratorHintScenarios() {
        DummyHint dummy = new DummyHint("dummy");
        // Scenario 1: set a simple String hint.
        Arguments stringHint = Arguments.of(null, "simpleStringHint", "simpleStringHint", "After calling setConfiguratorHint(\"simpleStringHint\"), getConfiguratorHint() should return the same String instance.");
        // Scenario 2: set an Integer hint.
        Integer intHint = Integer.valueOf(12345);
        Arguments integerHint = Arguments.of(null, intHint, intHint, "After calling setConfiguratorHint(Integer.valueOf(12345)), getConfiguratorHint() should return the same Integer instance.");
        // Scenario 3: set a custom object hint.
        Arguments customObjectHint = Arguments.of(null, dummy, dummy, "After setting a custom DummyHint object, getConfiguratorHint() should return the same object reference.");
        // Scenario 4: overwrite an existing hint with null.
        Arguments overwriteWithNull = Arguments.of("temporaryHint", null, null, "If a configurator hint was previously set and then setConfiguratorHint(null) is called, getConfiguratorHint() should return null.");
        // Scenario 5: set the same reference multiple times.
        Arguments sameReferenceMultipleSets = Arguments.of(null, dummy, dummy, "When the same DummyHint instance is set multiple times via setConfiguratorHint, getConfiguratorHint() should consistently return that exact instance.");
        return Stream.of(stringHint, integerHint, customObjectHint, overwriteWithNull, sameReferenceMultipleSets);
    }

    @Test
    void getConfiguratorHint_returnsNullWhenConstructorWithoutHintIsUsed() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        assertNull(mic.getConfiguratorHint(), "When the constructor without a configurator hint is used, getConfiguratorHint() should return null.");
    }

    @Test
    void getConfiguratorHint_returnsHintProvidedInTwoArgConstructor() {
        Object expectedHint = new Object();
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, expectedHint);
        assertSame(expectedHint, mic.getConfiguratorHint(), "The hint supplied to the (Context, Object) constructor must be returned unchanged.");
    }

    @Test
    void getConfiguratorHint_returnsHintSetViaSetter() {
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        String hint = "my-configurator-hint";
        mic.setConfiguratorHint(hint);
        assertEquals(hint, mic.getConfiguratorHint(), "After calling setConfiguratorHint, getConfiguratorHint should return the new value.");
    }

    @Test
    void getConfiguratorHint_isCopiedCorrectlyByCopyConstructor() {
        // Arrange – original instance with a hint
        String originalHint = "original-hint";
        ModelInterpretationContext original = new ModelInterpretationContext(mockContext, originalHint);
        // Act – create a copy using the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // Assert – the hint is the same object (or equal) in the copy
        assertEquals(originalHint, copy.getConfiguratorHint(), "The copy‑constructor must preserve the configurator hint from the original instance.");
    }

    /**
     * Parameterized test that exercises {@code setConfiguratorHint(Object)} with a variety of
     * inputs and verifies that {@code getConfiguratorHint()} returns the expected reference
     * (or {@code null}).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideConfiguratorHintScenarios")
    void testSetConfiguratorHint_andGet(Object initialHint, Object newHint, Object expectedResult, String description) {
        // Arrange: fresh context for each iteration
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // If the scenario specifies an initial hint, set it first.
        if (initialHint != null) {
            mic.setConfiguratorHint(initialHint);
        }
        // Act: set the new hint (may be null) and retrieve it.
        mic.setConfiguratorHint(newHint);
        Object actual = mic.getConfiguratorHint();
        // Assert: depending on the expected result, use the appropriate assertion.
        if (expectedResult == null) {
            assertNull(actual, description);
        } else {
            // For reference‑equality checks we use assertSame.
            assertSame(expectedResult, actual, description);
        }
    }
}
