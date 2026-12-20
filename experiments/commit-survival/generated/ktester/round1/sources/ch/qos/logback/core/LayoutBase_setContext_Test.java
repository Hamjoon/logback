package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setContext_Test {

    private TestLayout layout;

    @Mock
    private Context // Mockito will provide a mock Context instance
    mockContext;

    /**
     * Minimal concrete subclass of {@link LayoutBase} used only for testing.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String doLayout(String event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (helpful when running many tests)
        layout = null;
    }

    @Test
    void setContext_assignsProvidedContext() {
        // GIVEN – a fresh layout instance and a mocked Context (already injected by Mockito)
        // WHEN – the context is set
        layout.setContext(mockContext);
        // THEN – the layout should return exactly the same Context instance
        assertSame(mockContext, layout.getContext(), "LayoutBase#setContext should store the provided Context instance");
    }

    @Test
    void setContext_allowsNullContext() {
        // GIVEN – a layout that already has a non‑null context
        layout.setContext(mockContext);
        assertNotNull(layout.getContext(), "Pre‑condition: context should be non‑null");
        // WHEN – we set the context to null
        layout.setContext(null);
        // THEN – getContext should now return null
        assertNull(layout.getContext(), "LayoutBase#setContext should allow null and reflect it via getContext");
    }

    /**
     * Verify that a second call to {@code setContext} overwrites the previously
     * stored {@link Context}. This corresponds to the JSON test case where two
     * distinct contexts are set sequentially.
     */
    @Test
    void setContext_overwritesPreviousContext() {
        // GIVEN – two distinct mock Context instances
        Context firstContext = mock(Context.class, "first");
        Context secondContext = mock(Context.class, "second");
        // WHEN – set the first context, then replace it with the second
        layout.setContext(firstContext);
        assertSame(firstContext, layout.getContext(), "Pre‑condition: first context should be stored");
        layout.setContext(secondContext);
        // THEN – the layout should now return the second context
        assertSame(secondContext, layout.getContext(), "After a second setContext call, the stored Context should be the latest one");
    }
}
