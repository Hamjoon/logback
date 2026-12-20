package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class InsertFromJNDIModel_setAs_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private InsertFromJNDIModel model;

    /**
     * Sample value used for the {@code as} attribute.
     */
    private static final String SAMPLE_AS = "sampleAsValue";

    @BeforeEach
    void setupBeforeEach() {
        // Create a new model instance before each test to guarantee isolation.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but emphasizes cleanup.
        model = null;
    }

    @Test
    @DisplayName("setAs should store the provided value and be retrievable via getAs")
    void setAs_ShouldUpdateAsField() {
        // given – a fresh model instance (already prepared in @BeforeEach)
        // when – we set the 'as' attribute
        model.setAs(SAMPLE_AS);
        // then – the getter must return exactly the value we set
        assertEquals(SAMPLE_AS, model.getAs(), "The value returned by getAs() should match the one supplied to setAs()");
    }

    @Test
    @DisplayName("setAs with null should store null and be retrievable via getAs")
    void setAs_NullValue_ShouldStoreNull() {
        // given – a fresh model instance
        // when – we set the 'as' attribute to null
        model.setAs(null);
        // then – the getter should return null
        assertNull(model.getAs(), "The getter should return null when setAs(null) is invoked");
    }

    @Test
    @DisplayName("setAs should not affect other properties")
    void setAs_ShouldNotAlterOtherFields() {
        // given – initialise other fields with distinct values
        String envEntry = "myEnvEntry";
        String scope = "myScope";
        model.setEnvEntryName(envEntry);
        model.setScopeStr(scope);
        model.setAs("initialAs");
        // when – change only the 'as' field
        model.setAs(SAMPLE_AS);
        // then – other fields remain unchanged
        assertEquals(envEntry, model.getEnvEntryName(), "envEntryName must remain unchanged after setAs");
        assertEquals(scope, model.getScopeStr(), "scopeStr must remain unchanged after setAs");
        assertEquals(SAMPLE_AS, model.getAs(), "as must be updated to the new value");
    }

    @ParameterizedTest(name = "[{index}] setAs({0}) → getAs() = {1}")
    @CsvSource({ // regular non‑empty string
    "'myAlias', myAlias", // empty string (must be quoted to keep the value)
    "'', ''", // null value – represented by the literal string NULL, will be converted to null
    "NULL, " })
    @DisplayName("Basic setter tests – regular, empty and null values")
    void setAs_BasicValues(String input, String expected) {
        // Convert the CSV literal "NULL" to an actual null reference
        String valueToSet = "NULL".equals(input) ? null : input;
        // when – set the value (could be null, empty or regular)
        model.setAs(valueToSet);
        // then – the getter must return the exact same value (null stays null)
        assertEquals(expected, model.getAs(), () -> "After setAs(" + valueToSet + "), getAs() should return " + expected);
    }

    @Test
    @DisplayName("setAs called twice with the same value should keep that value")
    void setAs_DuplicateValue_Idempotent() {
        // given – a specific value
        String duplicate = "duplicate";
        // when – set it twice
        model.setAs(duplicate);
        model.setAs(duplicate);
        // then – getter still returns the same value
        assertEquals(duplicate, model.getAs(), "Calling setAs with the same value repeatedly must not change the stored value");
    }

    @Test
    @DisplayName("setAs should overwrite a previous value with a new one")
    void setAs_OverwritePreviousValue() {
        // when – set first value then a second distinct value
        model.setAs("first");
        model.setAs("second");
        // then – the last value wins
        assertEquals("second", model.getAs(), "The second call to setAs should replace the previous value");
    }
}
