package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getContext_Test {

    /**
     * Instance created with the default constructor.
     */
    private ContextAwareBase defaultInstance;

    /**
     * Instance created with the constructor that accepts a declared origin.
     */
    private ContextAwareBase originInstance;

    /**
     * Mocked Context that will be injected via setContext(..).
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked ContextAware used as the declared origin for the second constructor.
     */
    @Mock
    private ContextAware mockDeclaredOrigin;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for this test method.
        MockitoAnnotations.openMocks(this);
        // Create fresh instances for each test to avoid cross‑test contamination.
        defaultInstance = new ContextAwareBase();
        originInstance = new ContextAwareBase(mockDeclaredOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helpful for memory‑leak detection tools.
        defaultInstance = null;
        originInstance = null;
        mockContext = null;
        mockDeclaredOrigin = null;
    }

    @Test
    void getContext_returnsNull_whenNeverSet() {
        // GIVEN – a freshly constructed ContextAwareBase (default constructor)
        // WHEN
        Context ctx = defaultInstance.getContext();
        // THEN
        assertNull(ctx, "Context should be null before setContext is invoked");
    }

    @Test
    void getContext_returnsSameInstance_afterSetContext() {
        // GIVEN
        defaultInstance.setContext(mockContext);
        // WHEN
        Context ctx = defaultInstance.getContext();
        // THEN
        assertSame(mockContext, ctx, "getContext should return the Context that was set");
    }

    @Test
    void getContext_worksWithDeclaredOriginConstructor() {
        // GIVEN – an instance created with the declaredOrigin constructor
        originInstance.setContext(mockContext);
        // WHEN
        Context ctx = originInstance.getContext();
        // THEN
        assertSame(mockContext, ctx, "getContext should work regardless of which constructor was used");
    }
}
