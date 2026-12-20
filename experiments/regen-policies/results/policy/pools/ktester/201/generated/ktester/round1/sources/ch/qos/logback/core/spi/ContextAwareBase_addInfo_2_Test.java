package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_2_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    ContextAwareBase contextAwareBase;

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – the stub may be unused in some tests (e.g. null‑context test)
        lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test and inject the mocked context
        contextAwareBase = new ContextAwareBase();
        contextAwareBase.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        clearInvocations(mockContext, mockStatusManager);
    }

    /**
     * Supplies test data for {@link #addInfo_ShouldCreateInfoStatus_WithMessageAndThrowable}.
     *
     * @return a stream of arguments: message and throwable (may be {@code null})
     */
    private static Stream<Arguments> provideInfoMessagesAndThrowables() {
        return Stream.of(Arguments.of("simple info message", new IllegalArgumentException("illegal argument")), Arguments.of("info with null throwable", null));
    }

    @Test
    void addInfo_ShouldCreateInfoStatus_WithMessageAndThrowable() {
        // given
        String message = "test info message";
        RuntimeException exception = new RuntimeException("root cause");
        // when
        contextAwareBase.addInfo(message, exception);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "Captured status should be an InfoStatus");
        assertEquals(message, captured.getMessage(), "Message should match the one passed to addInfo");
        assertEquals(contextAwareBase, captured.getOrigin(), "Origin should be the ContextAwareBase instance");
        // InfoStatus exposes the throwable via getThrowable()
        Throwable capturedThrowable = ((InfoStatus) captured).getThrowable();
        assertSame(exception, capturedThrowable, "Throwable should be the same instance passed to addInfo");
    }

    @Test
    void addInfo_ShouldCreateInfoStatus_WithMessageAndNullThrowable() {
        // given
        String message = "info with null throwable";
        // when
        contextAwareBase.addInfo(message, null);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "Captured status should be an InfoStatus");
        assertEquals(message, captured.getMessage());
        assertEquals(contextAwareBase, captured.getOrigin());
        Throwable capturedThrowable = ((InfoStatus) captured).getThrowable();
        assertNull(capturedThrowable, "Throwable should be null when null is passed to addInfo");
    }

    /**
     * Verifies that calling {@code addInfo} without a configured {@link Context}
     * results in a {@link NullPointerException}. This mirrors the real behaviour
     * of {@code ContextAwareBase} which expects a non‑null context.
     */
    @Test
    void addInfo_WhenContextIsNull_ShouldThrowNullPointerException() {
        // Arrange: use a fresh instance that has never had a context set
        // no context set
        ContextAwareBase unauthenticated = new ContextAwareBase();
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> unauthenticated.addInfo("msg", new RuntimeException("ex")), "addInfo should throw NPE when context is null");
        // Ensure no interaction with the (now absent) StatusManager occurred
        verifyNoInteractions(mockStatusManager);
        // optional sanity check
        assertNotNull(npe.getMessage());
    }

    /**
     * Verifies that calling {@code addInfo} without a configured {@link Context}
     * does **not** throw an exception. The method should simply log a warning
     * (as observed in the console output) and refrain from interacting with a
     * {@link StatusManager}.
     */
    @Test
    void addInfo_WhenContextIsNull_ShouldNotThrowException() {
        // Arrange: a fresh instance without a context
        ContextAwareBase unauthenticated = new ContextAwareBase();
        // Act: invoke the method – it should complete normally
        assertDoesNotThrow(() -> unauthenticated.addInfo("msg", new RuntimeException("ex")));
        // Assert: no interaction with a (non‑existent) StatusManager
        verifyNoInteractions(mockStatusManager);
    }
}
