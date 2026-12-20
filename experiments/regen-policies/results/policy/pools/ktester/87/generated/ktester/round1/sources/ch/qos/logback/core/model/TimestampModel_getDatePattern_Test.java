package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TimestampModel#getDatePattern()}.
 *
 * <p>The tests verify that the getter returns the value previously set via
 * {@link TimestampModel#setDatePattern(String)} and that it returns {@code null}
 * when no value has been assigned.</p>
 */
class TimestampModel_getDatePattern_Test{

    /** Instance of the class under test. */
    private TimestampModel timestampModel;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        timestampModel = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("getDatePattern() returns the value set by setDatePattern(String)")
    void getDatePattern_returnsSetValue() {
        // given
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        timestampModel.setDatePattern(expectedPattern);

        // when
        String actualPattern = timestampModel.getDatePattern();

        // then
        assertEquals(expectedPattern, actualPattern,
                "The getter should return the exact pattern that was set.");
    }

    @Test
    @DisplayName("getDatePattern() returns null when no pattern has been set")
    void getDatePattern_returnsNullWhenUnset() {
        // given – no call to setDatePattern, the default field value is null

        // when
        String actualPattern = timestampModel.getDatePattern();

        // then
        assertNull(actualPattern,
                "The getter should return null if the date pattern has not been initialised.");
    }

    @Test
    @DisplayName("getDatePattern() correctly returns null after being explicitly set to null")
    void getDatePattern_returnsNullWhenExplicitlySetToNull() {
        // given
        timestampModel.setDatePattern(null);

        // when
        String actualPattern = timestampModel.getDatePattern();

        // then
        assertNull(actualPattern,
                "The getter should return null when the pattern is explicitly set to null.");
    }
}