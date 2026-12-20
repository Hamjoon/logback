package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getPresentationHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass of {@link LayoutBase} used only for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        /**
         * Minimal implementation of the abstract {@code doLayout} method.
         * For testing purposes we simply return the {@code toString()} value
         * of the supplied event (or an empty string if the event is {@code null}).
         */
        @Override
        public String doLayout(Object event) {
            return event == null ? "" : event.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly required but keeps the pattern clear.
        layout = null;
    }

    @Test
    void getPresentationHeader_ShouldReturnNull_WhenNeverSet() {
        // Given – layout created in @BeforeEach, no header set
        // When
        String header = layout.getPresentationHeader();
        // Then
        assertNull(header, "Presentation header should be null if not set");
    }

    @Test
    void getPresentationHeader_ShouldReturnValueSetViaSetter() {
        // Given
        String expectedHeader = "=== LOG START ===";
        layout.setPresentationHeader(expectedHeader);
        // When
        String actualHeader = layout.getPresentationHeader();
        // Then
        assertEquals(expectedHeader, actualHeader, "Presentation header should return the value provided to setPresentationHeader");
    }
}
