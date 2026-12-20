package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getValue_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        propertyModel = null;
    }

    /**
     * Supplies the test data for {@link #getValue_behaviourAccordingToInput(String, String, String)}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>value to set via {@code setValue} (or {@code null} when we want to test the default state),</li>
     *   <li>the expected result from {@code getValue()},</li>
     *   <li>a human‑readable description.</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetValueScenarios() {
        return Stream.of(// Default state – never called setValue()
        Arguments.of(null, null, "When a newly instantiated PropertyModel has never had its value set, getValue() should return null (default field value)."), // Simple non‑empty string
        Arguments.of("simpleValue", "simpleValue", "After calling setValue(\"simpleValue\"), getValue() must return the exact string that was set."), // Empty string – should be returned as empty, not null
        Arguments.of("", "", "When the value is explicitly set to an empty string, getValue() should return an empty string, not null."), // Very long string – ensure no truncation occurs
        Arguments.of("This is a considerably longer string used to verify that getValue() correctly returns large payloads without truncation.", "This is a considerably longer string used to verify that getValue() correctly returns large payloads without truncation.", "Set a long string via setValue(...). getValue() should return the full string unchanged."), // Unicode and emoji characters – must be preserved verbatim
        Arguments.of("spécial_çhårß🚀", "spécial_çhårß🚀", "Set a string containing Unicode characters and emojis. getValue() must preserve and return all special characters exactly."));
    }

    @Test
    void getValue_returnsNullWhenNotSet() {
        // given: a newly created PropertyModel with no value assigned
        // when: getValue() is invoked
        String result = propertyModel.getValue();
        // then: the result should be null
        assertNull(result, "Expected getValue() to return null when no value has been set");
    }

    @Test
    void getValue_returnsAssignedValue() {
        // given: a PropertyModel with a specific value set
        String expected = "testValue";
        propertyModel.setValue(expected);
        // when: getValue() is invoked
        String result = propertyModel.getValue();
        // then: the result should match the assigned value
        assertEquals(expected, result, "getValue() should return the value that was set via setValue()");
    }

    @Test
    void getValue_isIndependentFromOtherAttributes() {
        // given: a PropertyModel with other attributes populated
        propertyModel.setFile("someFile");
        propertyModel.setResource("someResource");
        propertyModel.setScopeStr("someScope");
        propertyModel.setValue("onlyValue");
        // when: getValue() is invoked
        String result = propertyModel.getValue();
        // then: it should return the value irrespective of other fields
        assertEquals("onlyValue", result);
    }

    /**
     * Parameterized test that iterates over the different scenarios described in the
     * JSON test case definition. The {@code expected} value is {@code null} for the
     * "never set" case – in that situation we deliberately do **not** call {@code setValue}.
     */
    @ParameterizedTest(name = "{index} => description=''{2}'', expected=''{1}''")
    @MethodSource("provideGetValueScenarios")
    void getValue_behaviourAccordingToInput(String inputValue, String expected, String description) {
        // given: a PropertyModel possibly pre‑populated with a value
        if (inputValue != null) {
            propertyModel.setValue(inputValue);
        }
        // when: getValue() is invoked
        String actual = propertyModel.getValue();
        // then: the returned value matches the expectation
        assertEquals(expected, actual, () -> "Failed scenario: " + description);
    }
}
