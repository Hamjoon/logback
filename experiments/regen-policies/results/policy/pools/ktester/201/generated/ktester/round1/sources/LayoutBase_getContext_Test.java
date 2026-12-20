package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getContext_Test {

    /**
     * Mocked {@link Context} supplied by Mockito.
     */
    @Mock
    Context mockContext;

    /**
     * Instance of the concrete layout used in each test.
     */
    private DummyLayout layout;

    /**
     * Simple concrete subclass of {@link LayoutBase} used for testing.
     */
    private static class DummyLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String doLayout(String event) {
            // No real formatting needed for the test – just return the event.
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh layout instance for every test method.
        layout = new DummyLayout();
        // Assign the mocked context so that getContext() can be exercised.
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly required.
        layout = null;
    }

    @Test
    @DisplayName("getContext() should return the Context that was set")
    void testGetContextReturnsSetContext() {
        // When
        Context returned = layout.getContext();
        // Then
        assertNotNull(returned, "Context should not be null after being set");
        assertSame(mockContext, returned, "Returned Context must be the same instance that was set");
    }

    @Test
    @DisplayName("getContext() should return null when no Context has been set")
    void testGetContextWhenNotSetReturnsNull() {
        // Given a new layout without calling setContext()
        DummyLayout freshLayout = new DummyLayout();
        // When
        Context returned = freshLayout.getContext();
        // Then
        assertNull(returned, "Context should be null when it has never been set");
    }
}
