package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.pattern.DynamicConverter;

class HTMLLayoutBase_getContentType_Test {

    private TestHTMLLayout layout;

    /**
     * Simple concrete subclass used only for testing the base implementation.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected java.util.Map<String, java.util.function.Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // Not needed for this test
            return java.util.Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        layout = new TestHTMLLayout();
        // The base class does not require any explicit start() for getContentType(),
        // but invoking start() mirrors typical usage and guarantees the object is
        // in a consistent state.
        layout.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset reference to help GC; no external resources to clean.
        layout = null;
    }

    /**
     * Supplies a stream of arguments, each consisting of a description and a
     * {@link Consumer} that mutates the {@link TestHTMLLayout} instance.
     */
    private static Stream<Arguments> layoutStateModifiers() {
        return Stream.of(arguments("setting a custom conversion pattern", (Consumer<TestHTMLLayout>) l -> l.setPattern("%msg")), arguments("setting a custom title", (Consumer<TestHTMLLayout>) l -> l.setTitle("My Custom Title")), arguments("assigning a non‑null CssBuilder", (Consumer<TestHTMLLayout>) l -> {
            CssBuilder mockCssBuilder = Mockito.mock(CssBuilder.class);
            l.setCssBuilder(mockCssBuilder);
        }), arguments("invoking start() again (re‑initialisation)", (Consumer<TestHTMLLayout>) TestHTMLLayout::start));
    }

    @Test
    @DisplayName("getContentType() should return the constant \"text/html\"")
    void getContentType_returnsTextHtml() {
        // Given – the layout instance is already created in @BeforeEach
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/html", contentType, "HTMLLayoutBase#getContentType() must return the MIME type \"text/html\"");
    }

    /**
     * Parameterized test that mutates the layout in various ways before invoking
     * {@code getContentType()}. The contract of the method is that it always
     * returns the same constant value, irrespective of internal state changes.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("layoutStateModifiers")
    @DisplayName("getContentType() must remain \"text/html\" after layout state changes")
    void getContentType_afterStateModification(String description, Consumer<TestHTMLLayout> stateModifier) {
        // Apply the specific state change for this iteration.
        stateModifier.accept(layout);
        // Verify that the content type is still the expected constant.
        assertEquals("text/html", layout.getContentType(), "After " + description + ", getContentType() must still return \"text/html\"");
    }
}