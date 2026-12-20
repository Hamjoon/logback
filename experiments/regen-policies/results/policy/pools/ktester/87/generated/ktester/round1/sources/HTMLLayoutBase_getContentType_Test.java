package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.lang.reflect.Field;

class HTMLLayoutBase_getContentType_Test {

    /**
     * Concrete instance of the abstract {@link HTMLLayoutBase} used for testing.
     */
    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that supplies the required abstract methods.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The default converter map is not relevant for the getContentType test.
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(Object event) {
                // The layout output is irrelevant for these tests.
                return "";
            }
        };
        // The LayoutBase contract expects start() to be called before use.
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        layout = null;
    }

    /**
     * Helper method to set a protected field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void getContentType_returnsTextHtml() {
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/html", contentType, "HTMLLayoutBase#getContentType() should return the MIME type \"text/html\"");
    }

    @Test
    void getContentType_isIdempotent() {
        // When
        String firstCall = layout.getContentType();
        String secondCall = layout.getContentType();
        // Then
        assertEquals(firstCall, secondCall, "Subsequent calls to getContentType() should return the same value");
    }

    /**
     * Confirm that a subclass of {@link HTMLLayoutBase} that does not override
     * {@code getContentType()} inherits the same constant return value.
     */
    @Test
    void getContentType_inheritedBySubclass() {
        // Given – a different concrete subclass that also does not override getContentType().
        HTMLLayoutBase<Object> anotherLayout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(Object event) {
                return "";
            }

            // Optionally override other methods to simulate a more realistic subclass.
            @Override
            public String getPattern() {
                return "%msg";
            }
        };
        anotherLayout.start();
        // When
        String contentType = anotherLayout.getContentType();
        // Then
        assertEquals("text/html", contentType, "Subclass should inherit the constant content type \"text/html\"");
    }

    /**
     * Defensive test: even if internal fields are mutated via reflection,
     * {@code getContentType()} must still return the constant value.
     */
    @Test
    void getContentType_ignoresInternalStateChanges() throws Exception {
        // Manipulate several protected fields using reflection.
        setField(layout, "title", "Changed Title");
        setField(layout, "pattern", "%d %p %c - %m%n");
        setField(layout, "counter", 999L);
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/html", contentType, "Internal state changes must not affect the constant content type");
    }
}
