package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IfModel_setCondition_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to guarantee isolation.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for memory‑intensive suites.
        ifModel = null;
    }

    private static Stream<Arguments> conditionProvider() {
        return Stream.of(// normal non‑empty string
        Arguments.of("debug", "debug"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t\n"));
    }

    private static Stream<Arguments> specialCharProvider() {
        return Stream.of(// assorted punctuation and escaped characters
        Arguments.of("!@#$%^&*()_+{}|:\"<>?[]\\;',./`~"), // Unicode characters (Japanese kanji + emoji)
        Arguments.of("漢字テスト🚀"));
    }

    @Test
    @DisplayName("setCondition should store the provided non‑null value")
    void setCondition_storesProvidedValue() {
        // Given
        String expectedCondition = "level == INFO";
        // When
        ifModel.setCondition(expectedCondition);
        // Then
        assertEquals(expectedCondition, ifModel.getCondition(), "The condition stored by setCondition should be retrievable via getCondition()");
    }

    @Test
    @DisplayName("setCondition should allow null values")
    void setCondition_allowsNull() {
        // Given
        String expectedCondition = null;
        // When
        ifModel.setCondition(expectedCondition);
        // Then
        assertNull(ifModel.getCondition(), "When null is passed to setCondition, getCondition should return null");
    }

    @Test
    @DisplayName("setCondition should overwrite a previous value")
    void setCondition_overwritesPreviousValue() {
        // Given
        String firstCondition = "initial";
        String secondCondition = "updated";
        // When – first set
        ifModel.setCondition(firstCondition);
        assertEquals(firstCondition, ifModel.getCondition(), "Initial condition should be set correctly");
        // When – second set
        ifModel.setCondition(secondCondition);
        // Then
        assertEquals(secondCondition, ifModel.getCondition(), "A subsequent call to setCondition should replace the previous value");
    }

    /**
     * Whitespace handling – strings consisting only of spaces, tabs, newlines, etc.
     */
    @ParameterizedTest(name = "[{index}] whitespace condition={0}")
    @MethodSource("whitespaceProvider")
    @DisplayName("setCondition preserves whitespace characters")
    void setCondition_preservesWhitespace(String condition) {
        // When
        ifModel.setCondition(condition);
        // Then
        assertEquals(condition, ifModel.getCondition(), "Whitespace strings must be stored unchanged");
    }

    /**
     * Special characters and Unicode handling.
     */
    @ParameterizedTest(name = "[{index}] special condition={0}")
    @MethodSource("specialCharProvider")
    @DisplayName("setCondition stores special‑character strings correctly")
    void setCondition_storesSpecialCharacters(String condition) {
        // When
        ifModel.setCondition(condition);
        // Then
        assertEquals(condition, ifModel.getCondition(), "Special‑character strings must be stored verbatim");
    }

    /**
     * Long string (100 characters) handling.
     */
    @Test
    @DisplayName("setCondition stores a 100‑character long string without truncation")
    void setCondition_longString() {
        // Given: 100 'a' characters
        String longString = "a".repeat(100);
        // When
        ifModel.setCondition(longString);
        // Then
        assertEquals(longString, ifModel.getCondition(), "A long string should be stored exactly as provided");
    }

    /**
     * Idempotent behaviour – setting the same value repeatedly should not change the stored value.
     */
    @Test
    @DisplayName("setCondition is idempotent for identical consecutive values")
    void setCondition_idempotent() {
        // Given
        String value = "repeat";
        // When – first call
        ifModel.setCondition(value);
        String afterFirst = ifModel.getCondition();
        // When – second identical call
        ifModel.setCondition(value);
        String afterSecond = ifModel.getCondition();
        // Then
        assertEquals(value, afterFirst, "First call should store the value");
        assertEquals(value, afterSecond, "Second identical call should leave the value unchanged");
    }

    /**
     * Verify that setting the condition does **not** modify the existing {@code branchState}.
     */
    @Test
    @DisplayName("setCondition does not affect previously set branchState")
    void setCondition_doesNotAffectBranchState() {
        // Pre‑condition: set branchState to true via the boolean proxy method
        ifModel.setBranchState(true);
        // capture reference
        Object beforeState = ifModel.getBranchState();
        // Action: set a new condition
        ifModel.setCondition("branchTest");
        // Assertion: the branchState reference must be unchanged
        assertSame(beforeState, ifModel.getBranchState(), "Setting condition must not alter the existing BranchState instance");
    }
}
