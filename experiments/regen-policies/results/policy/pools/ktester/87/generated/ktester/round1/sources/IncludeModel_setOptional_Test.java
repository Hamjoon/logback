package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IncludeModel#setOptional(String)}.
 *
 * The tests verify that the {@code optional} property is correctly stored
 * and retrieved via the corresponding getter. No external resources or
 * collaborators are required for this simple setter/getter pair.
 */
class IncludeModel_setOptional_Test{

    private IncludeModel includeModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector
        // and makes the intent of the test clear.
        includeModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("setOptional should store the provided value")
    void setOptional_storesValue() {
        // GIVEN
        String expected = "true";

        // WHEN
        includeModel.setOptional(expected);

        // THEN
        assertEquals(expected, includeModel.getOptional(),
                "The optional flag should be stored and returned unchanged");
    }

    @Test
    @DisplayName("setOptional should accept null without throwing")
    void setOptional_acceptsNull() {
        // GIVEN
        String expected = null;

        // WHEN
        includeModel.setOptional(expected);

        // THEN
        assertNull(includeModel.getOptional(),
                "When null is passed, getOptional() should return null");
    }

    @Test
    @DisplayName("setOptional should overwrite previous value")
    void setOptional_overwritesPreviousValue() {
        // GIVEN
        includeModel.setOptional("first");
        String expected = "second";

        // WHEN
        includeModel.setOptional(expected);

        // THEN
        assertEquals(expected, includeModel.getOptional(),
                "Subsequent calls to setOptional should replace the previous value");
    }
}