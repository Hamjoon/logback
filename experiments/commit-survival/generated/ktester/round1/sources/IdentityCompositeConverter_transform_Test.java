package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IdentityCompositeConverter_transform_Test {

    /**
     * Supplies the arguments for {@link #transform_ShouldReturnExpected(Object, String, String, String)}.
     * Each {@link Arguments} entry corresponds to one test case from the JSON payload.
     */
    private static Stream<Arguments> provideTransformCases() {
        return Stream.of(// Standard case: non‑null event and a regular non‑empty string
        Arguments.of(new Object(), "test", "test", "Standard case: non‑null event and a regular non‑empty string should be returned unchanged."), // Empty string: the method must return the empty string unchanged.
        Arguments.of(new Object(), "", "", "Empty string: the method must return the empty string unchanged."), // Null input string: the method should simply return null without throwing.
        Arguments.of(new Object(), null, null, "Null input string: the method should simply return null without throwing."), // Null event object: event is ignored, so the string is returned unchanged.
        Arguments.of(null, "sample", "sample", "Null event object: event is ignored, so the string is returned unchanged."), // Both parameters null: method returns null as the input string.
        Arguments.of(null, null, null, "Both parameters null: method returns null as the input string."), // Generic type variation: using an Integer as the event confirms that the method does not depend on the event type.
        Arguments.of(Integer.valueOf(42), "42 is the answer", "42 is the answer", "Generic type variation: using an Integer as the event confirms that the method does not depend on the event type."));
    }

    @Test
    void transform_ShouldReturnInputString_Unchanged() {
        // GIVEN
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String event = "someEvent";
        String input = "originalMessage";
        // WHEN
        String result = converter.transform(event, input);
        // THEN
        assertEquals(input, result, "The transform method should return the input string unchanged.");
    }

    @Test
    void transform_ShouldHandleNullInput() {
        // GIVEN
        IdentityCompositeConverter<Integer> converter = new IdentityCompositeConverter<>();
        Integer event = 42;
        String input = null;
        // WHEN
        String result = converter.transform(event, input);
        // THEN
        assertNull(result, "When the input string is null, transform should return null.");
    }

    /**
     * Parameterised test covering the exhaustive set of scenarios described in
     * the provided JSON test cases.
     *
     * @param event       the event object (may be {@code null})
     * @param in          the input string (may be {@code null})
     * @param expected    the expected result (identical to {@code in})
     * @param description textual description used as the test name
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideTransformCases")
    void transform_ShouldReturnExpected(Object event, String in, String expected, String description) {
        // GIVEN
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<>();
        // WHEN
        String result = converter.transform(event, in);
        // THEN
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }
}
