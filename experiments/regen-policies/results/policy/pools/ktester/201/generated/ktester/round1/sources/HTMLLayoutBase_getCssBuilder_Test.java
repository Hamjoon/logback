package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;
import java.util.Map;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getCssBuilder_Test {

    private TestHTMLLayoutBase layout;

    @Mock
    private CssBuilder mockCssBuilder;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // Not needed for the current tests – return an empty map.
            return java.util.Collections.emptyMap();
        }

        @Override
        public String getFileHeader() {
            return "";
        }

        @Override
        public String getFileFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        /**
         * Minimal implementation of the abstract {@code doLayout} method required by
         * {@link HTMLLayoutBase}. The tests do not depend on its behavior, so we simply
         * return an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    @Test
    void cssBuilderIsNullByDefault() {
        // GIVEN – a freshly created layout (setUpBeforeEach already did this)
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN
        assertNull(result, "CssBuilder should be null before it is explicitly set");
    }

    @Test
    void getCssBuilderReturnsPreviouslySetInstance() {
        // GIVEN
        layout.setCssBuilder(mockCssBuilder);
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN
        assertSame(mockCssBuilder, result, "getCssBuilder() must return the exact instance that was set via setCssBuilder()");
    }

    @Test
    void setCssBuilderExplicitlyToNullReturnsNull() {
        // GIVEN – a layout where a non‑null builder has been set first (optional)
        layout.setCssBuilder(mockCssBuilder);
        // WHEN – explicitly set to null
        layout.setCssBuilder(null);
        CssBuilder result = layout.getCssBuilder();
        // THEN – the getter should reflect the null assignment
        assertNull(result, "After calling setCssBuilder(null), getCssBuilder() must return null");
    }

    @Test
    void getCssBuilderReflectsLatestAssignmentAfterMultipleSets() {
        // GIVEN – two distinct CssBuilder instances (using Mockito mocks)
        CssBuilder firstBuilder = mock(CssBuilder.class);
        CssBuilder secondBuilder = mock(CssBuilder.class);
        // first assignment
        layout.setCssBuilder(firstBuilder);
        // second (overwriting) assignment
        layout.setCssBuilder(secondBuilder);
        // WHEN
        CssBuilder result = layout.getCssBuilder();
        // THEN – the latest (second) instance should be returned
        assertSame(secondBuilder, result, "getCssBuilder() should return the most recent CssBuilder set via setCssBuilder()");
    }
}