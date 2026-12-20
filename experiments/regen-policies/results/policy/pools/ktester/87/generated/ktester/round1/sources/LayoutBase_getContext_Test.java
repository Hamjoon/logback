package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getContext_Test {

    /**
     * Mocked {@link Context} that will be injected into the layout instance.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test – a fresh layout for each test method.
     */
    private TestLayoutBase layout;

    /**
     * A simple concrete subclass of {@link LayoutBase} used only for testing.
     */
    private static class TestLayoutBase extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // No‑op for testing – we are not interested in the layout output.
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new layout instance before each test to guarantee isolation.
        layout = new TestLayoutBase();
        // Inject the mocked context – this is the operation whose effect we will verify.
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to aid garbage collection; not strictly required.
        layout = null;
    }

    @Test
    @DisplayName("getContext() returns the Context that was set via setContext()")
    void getContextReturnsSetContext() {
        // When
        Context returned = layout.getContext();
        // Then
        assertSame(mockContext, returned, "LayoutBase.getContext() should return the exact Context instance that was supplied via setContext()");
    }

    @Test
    @DisplayName("getContext() returns null when no Context has been set")
    void getContextReturnsNullWhenNotSet() {
        // Given a brand‑new layout instance without calling setContext()
        TestLayoutBase freshLayout = new TestLayoutBase();
        // When
        Context returned = freshLayout.getContext();
        // Then
        assertNull(returned, "LayoutBase.getContext() should return null if setContext() has never been invoked");
    }

    @Test
    @DisplayName("getContext() returns null after an explicit setContext(null) call")
    void getContextReturnsNullAfterExplicitNullSet() {
        // layout already has a mock context from @BeforeEach.
        // When we explicitly set the context to null…
        layout.setContext(null);
        // Then getContext() must return null.
        assertNull(layout.getContext(), "After setContext(null) the layout should report a null Context");
    }

    @Test
    @DisplayName("getContext() returns a custom non‑mock Context instance")
    void getContextReturnsCustomContextInstance() {
        // Use a simple concrete Context implementation provided by Logback.
        Context customContext = new ContextBase();
        // Replace the default mock with the custom instance.
        layout.setContext(customContext);
        // Verify identity preservation.
        assertSame(customContext, layout.getContext(), "LayoutBase.getContext() should return the exact custom Context instance that was set");
    }

    @Test
    @DisplayName("getContext() returns the most recently set Context after multiple calls")
    void getContextReturnsMostRecentContextAfterMultipleSets() {
        // First context – the mock injected by @BeforeEach.
        Context firstContext = layout.getContext();
        assertSame(mockContext, firstContext, "Pre‑condition: layout should initially hold the mock context");
        // Second context – a new concrete Context instance.
        Context secondContext = new ContextBase();
        layout.setContext(secondContext);
        // Third context – another mock created on‑the‑fly.
        Context thirdContext = mock(Context.class);
        layout.setContext(thirdContext);
        // The layout must now return the third (most recent) context.
        assertSame(thirdContext, layout.getContext(), "After multiple setContext calls, getContext() must return the last Context supplied");
    }

    @Test
    @DisplayName("getContext() correctly returns a Mockito mock Context")
    void getContextReturnsMockContext() {
        // The layout already contains the @Mock field `mockContext`.
        Context returned = layout.getContext();
        // Identity check ensures the mock is preserved.
        assertSame(mockContext, returned, "When a Mockito mock Context is set, getContext() should return that mock instance");
    }
}
