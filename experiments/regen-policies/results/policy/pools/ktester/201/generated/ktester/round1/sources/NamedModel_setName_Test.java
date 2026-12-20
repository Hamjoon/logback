package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class NamedModel_setName_Test {

    private NamedModel namedModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        namedModel = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the intent explicit
        namedModel = null;
    }

    @Test
    void setName_assignsGivenValue() {
        // given
        String expectedName = "myModel";
        // when
        namedModel.setName(expectedName);
        // then
        assertEquals(expectedName, namedModel.getName(), "setName should store the provided name and getName should return it");
    }

    @Test
    void setName_allowsNullValue() {
        // given
        String expectedName = null;
        // when
        namedModel.setName(expectedName);
        // then
        assertNull(namedModel.getName(), "setName should allow null and getName should return null");
    }

    /**
     * Parameterized test covering a range of typical and edge‑case string values,
     * including empty strings, whitespace, and Unicode characters.
     *
     * @param input the name to set
     */
    @ParameterizedTest
    // supplies null and ""
    @NullAndEmptySource
    @ValueSource(strings = { // single space
    " ", // multiple spaces
    "   ", // whitespace characters
    "\t\n", // alphanumeric with dash
    "model-123", // non‑ASCII Unicode characters
    "模型", "name_with_underscores", "name-with-dashes", "name.with.dots", "1234567890" })
    void setName_handlesVariousStringInputs(String input) {
        // when
        namedModel.setName(input);
        // then
        assertEquals(input, namedModel.getName(), () -> "setName should correctly store and return the value: " + String.valueOf(input));
    }
}
