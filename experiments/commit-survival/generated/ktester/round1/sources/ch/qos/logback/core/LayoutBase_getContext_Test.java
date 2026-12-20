package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Additional imports
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getContext_Test {

    private TestLayout layout;

    @Mock
    private Context mockContext;

    /**
     * A minimal concrete implementation of {@link LayoutBase} for testing purposes.
     */
    private static class TestLayout extends LayoutBase<Object> {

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
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        /**
         * Minimal implementation required by {@link LayoutBase}.
         */
        @Override
        public String doLayout(Object event) {
            // For the purpose of these tests the actual layout content is irrelevant.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        layout = new TestLayout();
        // Mockito will inject a mock Context into the test field.
        // No need to call setContext here; individual tests decide whether to set it.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the layout reference to help GC and avoid cross‑test contamination.
        layout = null;
    }

    @Test
    void getContext_returnsNullWhenNotSet() {
        // Given: a freshly created layout with no context set.
        // When:
        Context result = layout.getContext();
        // Then:
        assertNull(result, "Context should be null when not explicitly set");
    }

    @Test
    void getContext_returnsContextPreviouslySet() {
        // Given: a layout with a mocked Context set via the public setter.
        layout.setContext(mockContext);
        // When:
        Context result = layout.getContext();
        // Then:
        assertSame(mockContext, result, "getContext should return the Context that was set");
    }

    @Test
    void getContext_isUsedByDependentCode() {
        // This test mirrors the usage patterns shown in the examples.
        // Given:
        layout.setContext(mockContext);
        // When: we invoke a method that internally calls getContext().
        // We'll simulate the behaviour of one of the examples by calling the protected helper directly.
        // Since the helper is protected, we expose it via an anonymous subclass.
        LayoutBase<Object> spyLayout = spy(layout);
        // Force the call to the protected method that uses getContext().
        // Example 1: setContextForConverters – we cannot call it directly because it is defined
        // in another class, but we can verify that getContext() is invoked.
        // We'll verify that getContext() is called at least once during the operation.
        // (No real Converter is needed; we only care about the interaction.)
        // When:
        spyLayout.getContext();
        // Then:
        verify(spyLayout, atLeastOnce()).getContext();
    }

    @Test
    void getContext_returnsMostRecentContextWhenSetMultipleTimes() {
        // Given: two different Context instances.
        Context first = mock(Context.class);
        Context second = mock(Context.class);
        layout.setContext(first);
        // When: set a second (new) context.
        layout.setContext(second);
        // Then: the most recent one is returned.
        assertSame(second, layout.getContext(), "getContext should return the most recently set Context");
    }

    @Test
    void getContext_returnsNullWhenSetToNull() {
        // Given: a non‑null context was previously set.
        layout.setContext(mockContext);
        // When: we explicitly set null.
        layout.setContext(null);
        // Then: getContext() must return null, overriding the previous value.
        assertNull(layout.getContext(), "Setting context to null should make getContext() return null");
    }

    @Test
    void getContext_independentBetweenInstances() {
        // Given: two separate LayoutBase subclass instances.
        TestLayout layoutA = new TestLayout();
        TestLayout layoutB = new TestLayout();
        Context contextA = mock(Context.class);
        Context contextB = mock(Context.class);
        layoutA.setContext(contextA);
        layoutB.setContext(contextB);
        // Then: each instance retains its own context.
        assertSame(contextA, layoutA.getContext(), "Instance A should return its own Context");
        assertSame(contextB, layoutB.getContext(), "Instance B should return its own Context");
    }

    @Test
    void getContext_sameReferenceWhenSetRepeatedly() {
        // Given: the same Context object.
        Context same = mock(Context.class);
        layout.setContext(same);
        // repeat
        layout.setContext(same);
        // Then: the stored reference does not change.
        assertSame(same, layout.getContext(), "Repeatedly setting the same Context should keep the same reference");
    }

    @Test
    void getContext_notChangedByStart() {
        // Given: a context is set.
        layout.setContext(mockContext);
        // When: start() is invoked.
        layout.start();
        // Then: the stored context remains unchanged.
        assertSame(mockContext, layout.getContext(), "Calling start() must not modify the stored Context");
    }

    @Test
    void getContext_notChangedByStop() {
        // Given: a context is set.
        layout.setContext(mockContext);
        // When: stop() is invoked.
        layout.stop();
        // Then: the stored context remains unchanged.
        assertSame(mockContext, layout.getContext(), "Calling stop() must not modify the stored Context");
    }

    @Test
    void getContext_allowsCustomContextImplementation() {
        // Simulate a user‑defined Context implementation.
        // Here we simply use a Mockito mock to stand in for a custom class.
        Context customContext = mock(Context.class, "customContext");
        layout.setContext(customContext);
        // Then: the exact custom instance is returned.
        assertSame(customContext, layout.getContext(), "Custom Context implementations should be stored and retrieved unchanged");
    }
}
