package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModel_getCondition_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        ifModel = null;
    }

    /**
     * Supplies test data for {@link #getCondition_ReturnsValue_AfterSet(String, String)}.
     *
     * @return a stream of arguments: {conditionToSet, expectedResult}
     */
    private static Stream<Arguments> provideConditionValues() {
        // Simple non‑null condition
        String simple = "simpleCondition";
        // Empty string
        String empty = "";
        // Whitespace preservation
        String whitespace = "   leading and trailing spaces   ";
        // Unicode + special characters
        String unicode = "特殊字符!@#$%^&*()_+";
        // Very long string (10,000 characters)
        String longString = "a".repeat(10_000);
        // Explicit null reset
        String nullReset = null;
        return Stream.of(Arguments.of(simple, simple), Arguments.of(empty, empty), Arguments.of(whitespace, whitespace), Arguments.of(unicode, unicode), Arguments.of(longString, longString), Arguments.of(nullReset, nullReset));
    }

    @Test
    @DisplayName("getCondition() returns null when condition is not set")
    void getCondition_ReturnsNull_ByDefault() {
        // Given: a freshly created IfModel (set up in @BeforeEach)
        // When
        String actual = ifModel.getCondition();
        // Then
        assertNull(actual, "Condition should be null before it is set");
    }

//     @Test
//     @DisplayName("getCondition() returns the value previously set via setCondition")
//     void getCondition_ReturnsValue_AfterSet() {
//         // Given – set the condition (the setter accepts null as a valid argument)
//         ifModel.setCondition(conditionToSet);
//         // When
//         String actual = ifModel.getCondition();
//         // Then
//         assertEquals(expected, actual, () -> "After setCondition(\"" + conditionToSet + "\"), getCondition() should return the same value");
//     }
}