package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ContextAwareBase#addInfo(String)}.
 *
 * The method should create an {@link InfoStatus} containing the supplied message
 * and the declared origin, then forward the status to the {@link StatusManager}
 * associated with the current {@link Context}.
 */
@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_Test{

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare the mock context to return a mock StatusManager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockContext, mockStatusManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void addInfo_createsInfoStatusWithMessageAndSelfOrigin_andAddsToStatusManager() {
        // GIVEN
        ContextAwareBase ca = new ContextAwareBase(); // declaredOrigin defaults to 'this'
        ca.setContext(mockContext);
        String testMessage = "sample info message";

        // WHEN
        ca.addInfo(testMessage);

        // THEN
        ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        InfoStatus capturedStatus = captor.getValue();
        assertEquals(testMessage, capturedStatus.getMessage(),
                "The InfoStatus should contain the message passed to addInfo");
        assertSame(ca, capturedStatus.getOrigin(),
                "When the default constructor is used, the origin should be the ContextAwareBase instance itself");
    }

    @Test
    void addInfo_usesDeclaredOriginProvidedInConstructor() {
        // GIVEN
        ContextAware declaredOrigin = mock(ContextAware.class);
        ContextAwareBase ca = new ContextAwareBase(declaredOrigin);
        ca.setContext(mockContext);
        String testMessage = "another info message";

        // WHEN
        ca.addInfo(testMessage);

        // THEN
        ArgumentCaptor<InfoStatus> captor = ArgumentCaptor.forClass(InfoStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        InfoStatus capturedStatus = captor.getValue();
        assertEquals(testMessage, capturedStatus.getMessage(),
                "The InfoStatus should contain the message passed to addInfo");
        assertSame(declaredOrigin, capturedStatus.getOrigin(),
                "The origin of the InfoStatus must be the object supplied via the constructor");
    }
}