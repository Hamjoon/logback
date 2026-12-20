package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ImportModel_setClassName_Test {

    /**
     * Instance under test.
     */
    private ImportModel importModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector.
        importModel = null;
    }

    @Test
    @DisplayName("setClassName should store the provided class name")
    void shouldStoreProvidedClassName() {
        // given
        String expectedClassName = "com.example.MyClass";
        // when
        importModel.setClassName(expectedClassName);
        // then
        assertEquals(expectedClassName, importModel.getClassName(), "The className retrieved via getClassName() should match the value set by setClassName()");
    }

    @Test
    @DisplayName("setClassName should accept null values")
    void shouldAcceptNullClassName() {
        // given
        String expectedClassName = null;
        // when
        importModel.setClassName(expectedClassName);
        // then
        assertNull(importModel.getClassName(), "The className should be null after setting a null value");
    }

    /**
     * Parameterized test covering a range of typical inputs:
     * <ul>
     *   <li>a normal class name</li>
     *   <li>an empty string</li>
     *   <li>a whitespace‑only string</li>
     *   <li>null (provided by {@code NullAndEmptySource})</li>
     * </ul>
     * The expectation is that {@code getClassName()} returns exactly what was passed to {@code setClassName()}.
     */
    @ParameterizedTest(name = "setClassName should store \"{0}\" correctly")
    @ValueSource(strings = { // regular fully‑qualified name
    "org.example.Foo", // empty string
    "", // whitespace only
    "   ", // name with inner‑class delimiter
    "MyClass$Inner" })
    // adds a second execution with null and an empty string (empty already covered)
    @NullAndEmptySource
    void shouldStoreVariousClassNames(String input) {
        // when
        importModel.setClassName(input);
        // then
        assertEquals(input, importModel.getClassName(), () -> "Expected getClassName() to return the same value that was set: " + String.valueOf(input));
    }
}
