package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class ImportModel_setClassName_Test {

    /**
     * Instance under test.
     */
    private ImportModel importModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh ImportModel instance for each test case.
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the reference to help GC and avoid accidental reuse.
        importModel = null;
    }

    @Test
    @DisplayName("setClassName should store the provided class name")
    void setClassNameStoresValue() {
        // GIVEN
        String expectedClassName = "com.example.MyClass";
        // WHEN
        importModel.setClassName(expectedClassName);
        // THEN
        assertEquals(expectedClassName, importModel.getClassName(), "The className field should contain the value passed to setClassName");
    }

    @Test
    @DisplayName("setClassName should accept an empty string")
    void setClassNameAcceptsEmptyString() {
        // GIVEN
        String expectedClassName = "";
        // WHEN
        importModel.setClassName(expectedClassName);
        // THEN
        assertEquals(expectedClassName, importModel.getClassName(), "The className field should be set to an empty string when provided");
    }

    @Test
    @DisplayName("setClassName should accept null without throwing")
    void setClassNameAcceptsNull() {
        // GIVEN
        String expectedClassName = null;
        // WHEN
        importModel.setClassName(expectedClassName);
        // THEN
        assertNull(importModel.getClassName(), "The className field should be null after setting null");
    }

    /**
     * Verifies that {@code setClassName} stores the exact value that is passed
     * to it. This parameterised test covers a typical fully‑qualified class name,
     * an empty string and a string containing whitespace.
     *
     * @param input the class name to set
     */
    @ParameterizedTest(name = "setClassName should store \"{0}\"")
    @ValueSource(strings = { "com.example.MyClass", "", // whitespace only – still a valid string for the setter
    "   " })
    void setClassNameStoresProvidedValue(String input) {
        // WHEN
        importModel.setClassName(input);
        // THEN
        assertEquals(input, importModel.getClassName(), "The className field should contain exactly the value passed to setClassName");
    }

    /**
     * Additional sanity check: ensure that the stored reference is the same
     * object that was supplied (i.e., no defensive copying is performed).
     */
    @Test
    @DisplayName("setClassName should retain the same String instance")
    void setClassNameRetainsSameInstance() {
        // GIVEN
        // creates a distinct instance
        String mutableString = new StringBuilder("MutableClass").toString();
        // WHEN
        importModel.setClassName(mutableString);
        // THEN
        assertSame(mutableString, importModel.getClassName(), "The stored className should be the same instance that was provided");
    }
}
