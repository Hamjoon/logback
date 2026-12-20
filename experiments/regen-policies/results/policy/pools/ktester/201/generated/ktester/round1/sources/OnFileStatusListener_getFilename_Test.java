package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getFilename_Test {

    /**
     * Instance of the class under test.
     */
    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state is kept between tests.
        listener = null;
    }

    @Test
    @DisplayName("getFilename() returns null when no filename has been set")
    void shouldReturnNullWhenFilenameNotSet() {
        // Given – a freshly created listener (setupBeforeEach)
        // When
        String result = listener.getFilename();
        // Then
        assertNull(result, "Filename should be null before it is set");
    }

    @Test
    @DisplayName("getFilename() returns the value previously set via setFilename(String)")
    void shouldReturnSetFilename() {
        // Given
        String expectedFilename = "logs/app.log";
        listener.setFilename(expectedFilename);
        // When
        String actualFilename = listener.getFilename();
        // Then
        assertEquals(expectedFilename, actualFilename, "getFilename() should return the filename that was set");
    }
}
