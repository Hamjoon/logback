package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Filter#getName()}.
 *
 * <p>The {@code Filter} class Filter_getName_Test, therefore a minimal concrete
 * implementation is provided inside the test class. The tests verify the
 * default state of the {@code name} field and the behaviour after invoking
 * {@link Filter#setName(String)}.</p>
 */
class Filter_getName_Test {

    /** A simple concrete filter used only for testing the {@code getName} method. */
    private Filter<Object> filter;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources are required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass of Filter.
        filter = new Filter<>() {
            @Override
            public FilterReply decide(Object event) {
                // The decision logic is irrelevant for the getName tests.
                return FilterReply.NEUTRAL;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse between tests.
        filter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup necessary.
    }

    @Test
    @DisplayName("getName() returns null when the name has not been set")
    void getName_ShouldReturnNull_ByDefault() {
        // Given – a freshly created filter (setUp already performed)

        // When
        String actualName = filter.getName();

        // Then
        assertNull(actualName, "The default name of a new Filter should be null");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName()")
    void getName_ShouldReturnSetValue() {
        // Given
        String expectedName = "myTestFilter";
        filter.setName(expectedName);

        // When
        String actualName = filter.getName();

        // Then
        assertEquals(expectedName, actualName,
                "getName() must return the exact value that was set with setName()");
    }
}