package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 *
 * The {@code TimestampModel} class TimestampModel_setTimeReference_Test,
 * therefore the test only verifies the state change performed by the
 * {@code setTimeReference} method.
 */
class TimestampModel_setTimeReference_Test {

    private TimestampModel model;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared between tests.
        model = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("setTimeReference should store the provided non‑null value")
    void setTimeReference_assignsNonNullValue() {
        // given
        String expected = "contextBirth";

        // when
        model.setTimeReference(expected);

        // then
        assertEquals(expected, model.getTimeReference(),
                "The timeReference field should contain the value passed to setTimeReference");
    }

    @Test
    @DisplayName("setTimeReference should allow null values")
    void setTimeReference_assignsNullValue() {
        // when
        model.setTimeReference(null);

        // then
        assertNull(model.getTimeReference(),
                "The timeReference field should be null after setting a null value");
    }
}