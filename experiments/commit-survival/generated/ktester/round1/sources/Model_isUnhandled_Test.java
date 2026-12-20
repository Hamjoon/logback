package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_isUnhandled_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse
        model = null;
    }

    @Test
    void isUnhandled_returnsTrue_whenModelHasNotBeenHandled() {
        // Given: a newly created Model (handled == false by default)
        // When
        boolean result = model.isUnhandled();
        // Then
        assertTrue(result, "A newly created Model should be unhandled (handled == false).");
    }

    @Test
    void isUnhandled_returnsFalse_whenModelHasBeenHandled() {
        // Given: a Model that has been marked as handled
        // this sets the internal 'handled' flag to true
        model.markAsHandled();
        // When
        boolean result = model.isUnhandled();
        // Then
        assertFalse(result, "After markAsHandled() the Model should not be unhandled.");
    }
}
