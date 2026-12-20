package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_setEnvEntryName_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful when debugging large test suites.
        model = null;
    }

    @Test
    void setEnvEntryName_assignsValueCorrectly() {
        // GIVEN
        String expectedEnvEntryName = "java:comp/env/jdbc/MyDataSource";
        // WHEN
        model.setEnvEntryName(expectedEnvEntryName);
        // THEN
        assertEquals(expectedEnvEntryName, model.getEnvEntryName(), "The envEntryName field should be set to the value passed to setEnvEntryName()");
    }

    @Test
    void setEnvEntryName_allowsNullValue() {
        // GIVEN
        String expectedEnvEntryName = null;
        // WHEN
        model.setEnvEntryName(expectedEnvEntryName);
        // THEN
        assertNull(model.getEnvEntryName(), "The envEntryName field should be null when setEnvEntryName(null) is called");
    }

    /**
     * Parameterized test covering a range of edge‑case inputs:
     * <ul>
     *   <li>{@code null} and empty string (via {@code @NullAndEmptySource})</li>
     *   <li>regular strings, strings with leading/trailing spaces, and Unicode characters.</li>
     * </ul>
     * The expectation is that the value is stored verbatim.
     */
    @ParameterizedTest(name = "setEnvEntryName with value \"{0}\" should be stored")
    @NullAndEmptySource
    @ValueSource(strings = { "env/entry/1", "   leadingSpace", "trailingSpace   ", // Chinese characters to ensure Unicode handling
    "特殊字符" })
    void setEnvEntryName_handlesVariousInputs(String input) {
        // WHEN
        model.setEnvEntryName(input);
        // THEN
        assertEquals(input, model.getEnvEntryName(), () -> "Expected envEntryName to be stored exactly as provided: " + input);
    }
}
