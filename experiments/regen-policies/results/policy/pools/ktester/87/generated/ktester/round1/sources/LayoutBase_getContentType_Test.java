package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class LayoutBase_getContentType_Test {

    /**
     * Concrete instance used in the tests.
     */
    private LayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of LayoutBase that implements the
        // required abstract method doLayout(Object). The implementation is not
        // relevant for the tests, so we simply return an empty string.
        layout = new LayoutBase<Object>() {

            @Override
            public String doLayout(Object event) {
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference to help GC and avoid accidental reuse.
        layout = null;
    }

    @Test
    @DisplayName("getContentType() should return \"text/plain\"")
    void testGetContentTypeReturnsPlainText() {
        // Given – the layout instance is already created in @BeforeEach
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/plain", contentType, "LayoutBase#getContentType() must return the default content type \"text/plain\"");
    }

    @Test
    @DisplayName("getContentType() after start() should still return \"text/plain\"")
    void testGetContentTypeAfterStartReturnsPlainText() {
        // Given – a layout instance that has been started
        // start may set the internal 'started' flag; we don't care about its implementation
        layout.start();
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/plain", contentType, "Even after start() the content type must remain the constant \"text/plain\"");
    }
}
