package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultDiscriminator_getDiscriminatingValue_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DefaultDiscriminator<Object> discriminator;

    /**
     * Simple user‑defined class – no special behaviour required.
     */
    private static class MyCustomClass {
        // empty on purpose
    }

    /**
     * Prepare a fresh {@link DefaultDiscriminator} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        discriminator = new DefaultDiscriminator<>();
    }

    /**
     * Clean up after each test execution.
     */
    @AfterEach
    void teardownAfterEach() {
        discriminator = null;
    }

    /**
     * Supplies the exhaustive list of inputs described in the JSON test case file.
     *
     * @return a stream of {@link Arguments} where each argument consists of a description
     *         and the actual input object.
     */
//     private static Stream<Arguments> provideDiscriminatingValues() {
//         return Stream.of(// null input
//         Arguments.of("null input", null), // generic Object instance
//         Arguments.of("new Object()", new Object()), // String instance
//         Arguments.of("new String(\"test\")", new String("test")), // Empty ArrayList
//         Arguments.of("new ArrayList<>()", new ArrayList<>()), // Integer wrapper
//         Arguments.of("Integer.valueOf(123)", Integer.valueOf(123)), // Double wrapper
//         Arguments.of("Double.valueOf(3.1415)", Double.valueOf(3.1415)), // User‑defined class instance
//         Arguments.of("new MyCustomClass()", new MyCustomClass()), // Enum constant
//         Arguments.of("MyEnum.VALUE", MyEnum.VALUE), // Instance of DefaultDiscriminator itself (as generic element)
//         Arguments.of("new DefaultDiscriminator<>()", new DefaultDiscriminator<>()), // HashMap instance
//         Arguments.of("new HashMap<>()", new HashMap<>()), // Lambda / functional interface instance
//         Arguments.of("Supplier<String> lambda", (Supplier<String>) () -> "test"));
//     }

    /**
     * Verify that {@code getDiscriminatingValue} always returns the constant
     * {@code DEFAULT}, irrespective of the input argument.
     */
    @Test
    void shouldReturnDefaultConstantForAnyInput() {
        // given
        // could be null, a String, etc.
        Object anyInput = new Object();
        // when
        String result = discriminator.getDiscriminatingValue(anyInput);
        // then
        assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value should be the DEFAULT constant");
    }

    /**
     * Additional sanity check: the method should also return {@code DEFAULT}
     * when the supplied argument is {@code null}.
     */
    @Test
    void shouldReturnDefaultWhenInputIsNull() {
        // given
        Object nullInput = null;
        // when
        String result = discriminator.getDiscriminatingValue(nullInput);
        // then
        assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value should be the DEFAULT constant even for null input");
    }

    /**
     * Parameterized test that feeds a variety of input objects to
     * {@link DefaultDiscriminator#getDiscriminatingValue(Object)} and verifies
     * that the constant {@link DefaultDiscriminator#DEFAULT} is always returned.
     *
     * @param description human‑readable description of the scenario (used as test display name)
     * @param input       the element passed to {@code getDiscriminatingValue}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideDiscriminatingValues")
    void shouldAlwaysReturnDefaultConstant(String description, Object input) {
        // when
        String result = discriminator.getDiscriminatingValue(input);
        // then
        assertEquals(DefaultDiscriminator.DEFAULT, result, () -> "Failed for scenario: " + description);
    }

    /**
     * Repeated invocation with {@code null} must consistently return the same constant.
     * This test runs the method several times to guard against accidental stateful
     * implementations.
     */
    @Test
    void shouldReturnConstantOnRepeatedNullInvocations() {
        for (int i = 0; i < 5; i++) {
            String result = discriminator.getDiscriminatingValue(null);
            assertEquals(DefaultDiscriminator.DEFAULT, result, "Invocation #" + (i + 1) + " with null did not return DEFAULT");
        }
    }
}