package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 */
class TimestampModel_setTimeReference_Test{

    private TimestampModel timestampModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        timestampModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("setTimeReference should store the provided non‑null value")
    void setTimeReferenceStoresValue() {
        // given
        String expected = "contextBirth";

        // when
        timestampModel.setTimeReference(expected);

        // then
        assertEquals(expected, timestampModel.getTimeReference(),
                "The timeReference field should contain the value set via setTimeReference");
    }

    @Test
    @DisplayName("setTimeReference should allow null values")
    void setTimeReferenceAllowsNull() {
        // given
        String expected = null;

        // when
        timestampModel.setTimeReference(expected);

        // then
        assertNull(timestampModel.getTimeReference(),
                "The timeReference field should be null after setting a null value");
    }

    @Test
    @DisplayName("setTimeReference should overwrite previous value")
    void setTimeReferenceOverwritesPreviousValue() {
        // given
        timestampModel.setTimeReference("firstValue");
        String newValue = "secondValue";

        // when
        timestampModel.setTimeReference(newValue);

        // then
        assertEquals(newValue, timestampModel.getTimeReference(),
                "The timeReference field should reflect the most recent value set");
    }
}