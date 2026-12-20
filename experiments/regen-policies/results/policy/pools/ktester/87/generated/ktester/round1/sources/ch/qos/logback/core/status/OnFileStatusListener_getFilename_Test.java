package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class OnFileStatusListener_getFilename_Test {

    /**
     * Instance under test.
     */
    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test to avoid cross‑test contamination.
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the garbage collector in long test suites.
        listener = null;
    }

    /**
     * Supplies the different filename values for the parameterized test above.
     * The first argument is the filename to set; the second argument is a
     * description used only for readability in the test report.
     */
    private static Stream<Arguments> provideFilenamesForGetFilename() {
        return Stream.of(// Regular filename
        Arguments.of("app.log", "Standard filename"), // Empty string – should be returned unchanged (not null)
        Arguments.of("", "Empty string"), // Whitespace only – should be returned unchanged
        Arguments.of("   ", "Whitespace-only string"), // Very long filename – ensure no truncation occurs
        Arguments.of("very_long_filename_...............................................................................................................log", "Very long filename"), // Unicode characters and emoji – must be preserved exactly
        Arguments.of("log_ß_Δ_🚀.txt", "Unicode and emoji characters"));
    }

    @Test
    @DisplayName("getFilename() should return null when no filename has been set")
    void getFilename_returnsNullByDefault() {
        // Given: a newly constructed listener (set up in @BeforeEach)
        // When
        String result = listener.getFilename();
        // Then
        assertNull(result, "Filename should be null before it is set");
    }

    @Test
    @DisplayName("getFilename() should return the value previously set via setFilename")
    void getFilename_returnsValueSetBySetter() {
        // Given
        String expectedFilename = "logs/app.log";
        listener.setFilename(expectedFilename);
        // When
        String actualFilename = listener.getFilename();
        // Then
        assertEquals(expectedFilename, actualFilename, "getFilename() should return the filename that was set via setFilename()");
    }

    /**
     * Verify that calling {@code setFilename(null)} does not throw and that
     * {@code getFilename()} subsequently returns {@code null}.
     */
    @Test
    @DisplayName("getFilename() should return null after setFilename(null) is called")
    void getFilename_returnsNullWhenSetToNull() {
        // Given
        listener.setFilename(null);
        // When
        String result = listener.getFilename();
        // Then
        assertNull(result, "Filename should be null after setFilename(null)");
    }
}
