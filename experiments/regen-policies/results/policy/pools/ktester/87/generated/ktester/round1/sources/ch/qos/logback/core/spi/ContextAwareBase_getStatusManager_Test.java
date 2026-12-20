package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getStatusManager_Test {

    private ContextAwareBase contextAwareBase;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh instance of the class under test before each test
        contextAwareBase = new ContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mocks and release resources
        reset(mockContext, mockStatusManager);
        mocks.close();
    }

    @Test
    void getStatusManager_returnsNullWhenContextIsNull() {
        // GIVEN: a ContextAwareBase whose context has not been set (defaults to null)
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "Expected getStatusManager() to return null when context is not set");
    }

    @Test
    void getStatusManager_returnsContextStatusManagerWhenContextIsSet() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNotNull(result, "Expected a non‑null StatusManager when context is set");
        assertSame(mockStatusManager, result, "Expected the StatusManager returned from the context");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_returnsNullWhenContextReturnsNull() {
        // GIVEN: a non‑null Context whose getStatusManager() is stubbed to return null
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "Expected getStatusManager() to return null when the injected context returns null");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_propagatesNullPointerExceptionFromContext() {
        // GIVEN: a Context that throws NullPointerException on getStatusManager()
        when(mockContext.getStatusManager()).thenThrow(new NullPointerException("context NPE"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> contextAwareBase.getStatusManager(), "Expected NullPointerException to be propagated");
        assertEquals("context NPE", thrown.getMessage());
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_propagatesIllegalStateExceptionFromContext() {
        // GIVEN: a Context that throws IllegalStateException on getStatusManager()
        when(mockContext.getStatusManager()).thenThrow(new IllegalStateException("illegal state"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> contextAwareBase.getStatusManager(), "Expected IllegalStateException to be propagated");
        assertEquals("illegal state", thrown.getMessage());
        verify(mockContext, times(1)).getStatusManager();
    }
}