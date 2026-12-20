package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TimestampModel#setDatePattern(String)}.
 *
 * The tests verify that the {@code datePattern} field is correctly
 * updated when {@code setDatePattern} is invoked. No external resources
 * or collaborators are required for this simple setter.
 */
class TimestampModel_setDatePattern_Test{

    /** Instance under test, created fresh before each test method. */
    private TimestampModel timestampModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // TimestampModel has a no‑arg constructor (inherited from NamedModel).
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        timestampModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("setDatePattern should store the provided pattern")
    void setDatePatternStoresValue() {
        // given
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";

        // when
        timestampModel.setDatePattern(expectedPattern);

        // then
        assertEquals(expectedPattern, timestampModel.getDatePattern(),
                "The datePattern field should contain the value passed to setDatePattern");
    }

    @Test
    @DisplayName("setDatePattern should accept null values")
    void setDatePatternAcceptsNull() {
        // given
        String expectedPattern = null;

        // when
        timestampModel.setDatePattern(expectedPattern);

        // then
        assertNull(timestampModel.getDatePattern(),
                "The datePattern field should be null after setting a null value");
    }
}