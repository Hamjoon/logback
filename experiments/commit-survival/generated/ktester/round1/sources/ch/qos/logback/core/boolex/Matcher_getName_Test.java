package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_getName_Test {

    private Matcher matcher;

    private Context context;

    /**
     * Simple immutable holder used only by the parameterised tests.
     */
    private static final class Action {

        private final String method;

        private final String value;

        Action(String method, String value) {
            this.method = method;
            this.value = value;
        }

        String method() {
            return method;
        }

        String value() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    /**
     * Provides all scenarios described in the JSON test‑case list.
     *
     * @return a stream of arguments: description, list of actions, expected result
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// Default name behavior
        Arguments.of("When a Matcher instance is created and no name is set, getName() should return null.", List.of(), null), // Set name to a non‑empty string
        Arguments.of("After calling setName(\"exampleName\"), getName() must return the same string.", List.of(new Action("setName", "\"exampleName\"")), "exampleName"), // Set name to an empty string
        Arguments.of("When the name is set to an empty string, getName() should return an empty string (not null).", List.of(new Action("setName", "\"\"")), ""), // Set name to null
        Arguments.of("If setName(null) is invoked, getName() should return null.", List.of(new Action("setName", "null")), null), // Multiple successive setName calls
        Arguments.of("After setting the name twice, the last value should be returned by getName().", List.of(new Action("setName", "\"first\""), new Action("setName", "\"second\"")), "second"), // Set name with whitespace only
        Arguments.of("When the name is set to a string containing only spaces, getName() should return that exact whitespace string.", List.of(new Action("setName", "\"   \"")), "   "), // Set name with Unicode characters
        Arguments.of("Setting the name to a Unicode string (including Japanese characters and an emoji) must be returned unchanged by getName().", List.of(new Action("setName", "\"名前😊\"")), "名前😊"), // Set name with special characters
        Arguments.of("A name containing a variety of punctuation and symbols should be stored and retrieved without alteration.", List.of(new Action("setName", "\"!@#$%^&*()_+[]{}|;:',.<>/?`~\"")), "!@#$%^&*()_+[]{}|;:',.<>/?`~"), // Set name after matcher is started
        Arguments.of("Calling start() does not affect name handling; after start, setName should still update the name and getName should return it.", List.of(new Action("start", "true"), new Action("setName", "\"startedName\"")), "startedName"), // Set name after matcher is stopped
        Arguments.of("Calling stop() does not clear the name; after stop, setName should still set the name and getName should return the new value.", List.of(new Action("stop", "true"), new Action("setName", "\"stoppedName\"")), "stoppedName"), // Set name with a very long string
        Arguments.of("A name consisting of 5000 'a' characters tests that getName can handle large strings without truncation or errors.", List.of(new Action("setName", "${'a'.repeat(5000)}")), "a".repeat(5000)), // Repeatedly set the same name
        Arguments.of("Setting the identical name multiple times should leave the stored value unchanged; getName must still return the repeated string.", List.of(new Action("setName", "\"repeat\""), new Action("setName", "\"repeat\""), new Action("setName", "\"repeat\"")), "repeat"), // Set name to empty after a non‑empty value
        Arguments.of("After a non‑empty name, setting the name to an empty string should result in getName() returning an empty string (not null).", List.of(new Action("setName", "\"nonEmpty\""), new Action("setName", "\"\"")), ""), // Set name to null after a non‑null value
        Arguments.of("When a previously set non‑null name is overwritten with null, getName() must return null.", List.of(new Action("setName", "\"temp\""), new Action("setName", "null")), null));
    }

    /**
     * Helper that converts the raw value from the JSON description into a Java {@link String}.
     *
     * <ul>
     *   <li>{@code "null"} → {@code null}</li>
     *   <li>{@code "\"text\""} → {@code text}</li>
     *   <li>{@code "${'a'.repeat(5000)}"} → a string of 5000 {@code 'a'} characters</li>
     * </ul>
     *
     * @param raw the raw value from the test definition
     * @return the corresponding Java string (or {@code null})
     */
    private static String parseStringValue(String raw) {
        if ("null".equals(raw)) {
            return null;
        }
        // Long‑string placeholder used in the JSON test data.
        if (raw.startsWith("${") && raw.endsWith("}")) {
            if (raw.equals("${'a'.repeat(5000)}")) {
                return "a".repeat(5000);
            }
            throw new IllegalArgumentException("Unsupported placeholder: " + raw);
        }
        // Normal quoted string – strip the surrounding double quotes.
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        // Fallback – treat the raw value as a literal string.
        return raw;
    }

    @Test
    void getName_returnsNullWhenNeverSet() {
        // Given: a Matcher whose name has not been set
        // When: getName() is invoked
        String actualName = matcher.getName();
        // Then: the result should be null
        assertNull(actualName, "Expected name to be null when not set");
    }

    @Test
    void getName_returnsValuePreviouslySet() {
        // Given: a Matcher with a specific name assigned
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        // When: getName() is called
        String actualName = matcher.getName();
        // Then: the returned name must match the one set earlier
        assertEquals(expectedName, actualName, "getName() should return the name that was set via setName()");
    }

    /**
     * Executes the supplied actions on the matcher and asserts that {@code getName()}
     * returns the expected value.
     *
     * @param description textual description (used as the test name)
     * @param actions     list of actions to perform before the assertion
     * @param expected    the expected result of {@code getName()} (null allowed)
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("nameProvider")
    void getName_variousScenarios(String description, List<Action> actions, String expected) {
        // Apply each action in order.
        for (Action action : actions) {
            switch(action.method()) {
                case "setName" ->
                    matcher.setName(parseStringValue(action.value()));
                case "start" ->
                    matcher.start();
                case "stop" ->
                    matcher.stop();
                default ->
                    fail("Unsupported action: " + action.method());
            }
        }
        // Verify the result.
        String actual = matcher.getName();
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
