package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultDiscriminator_getDiscriminatingValue_Test {

    /**
     * Instance used by all test methods.
     */
    private static DefaultDiscriminator<Object> discriminator;

    /**
     * Simple user‑defined event class used only for the last test case.
     */
    private static class CustomEvent {

        private final String type;

        private final int id;

        CustomEvent(String type, int id) {
            this.type = type;
            this.id = id;
        }
        // Getters are intentionally omitted – the discriminator does not inspect the object.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the shared DefaultDiscriminator instance once for the whole test class.
        discriminator = new DefaultDiscriminator<>();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared instance (helps the GC, not strictly necessary).
        discriminator = null;
    }

    /**
     * Supplies the arguments for {@link #testGetDiscriminatingValue(String, Object)}.
     */
    private static Stream<Arguments> provideDiscriminatingValues() {
        return Stream.of(// description, event instance
        Arguments.of("Passing a null argument should still return the constant DEFAULT value.", null), Arguments.of("Passing a non‑null String object; the method ignores the argument and returns DEFAULT.", "any string"), Arguments.of("Passing an Integer object; the discriminating value remains the constant DEFAULT.", Integer.valueOf(123)), Arguments.of("Passing a generic Object instance; the method should still return DEFAULT.", new Object()), Arguments.of("Passing a user‑defined class instance to verify that type does not affect the returned value.", new CustomEvent("type", 42)));
    }

    @Test
    void getDiscriminatingValue_shouldAlwaysReturnDefault_whenNonNullEventProvided() {
        // GIVEN
        String someEvent = "any event";
        // WHEN
        String result = discriminator.getDiscriminatingValue(someEvent);
        // THEN
        assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value must be the constant DEFAULT for any non‑null event.");
    }

    @Test
    void getDiscriminatingValue_shouldAlwaysReturnDefault_whenNullEventProvided() {
        // GIVEN
        Object nullEvent = null;
        // WHEN
        String result = discriminator.getDiscriminatingValue(nullEvent);
        // THEN
        assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value must be the constant DEFAULT even when the event is null.");
    }

    /**
     * Parameterised test that covers all cases defined in the JSON test data.
     *
     * <p>Each {@link Arguments} entry corresponds to one test case:
     * <ul>
     *   <li>null event</li>
     *   <li>String event</li>
     *   <li>Integer event</li>
     *   <li>plain Object event</li>
     *   <li>CustomEvent instance</li>
     * </ul>
     * The expected result for every case is the constant {@code "default"}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideDiscriminatingValues")
    void testGetDiscriminatingValue(String description, Object event) {
        // WHEN
        String result = discriminator.getDiscriminatingValue(event);
        // THEN
        assertEquals(DefaultDiscriminator.DEFAULT, result, "The discriminating value must be the constant DEFAULT for any event.");
    }
}
