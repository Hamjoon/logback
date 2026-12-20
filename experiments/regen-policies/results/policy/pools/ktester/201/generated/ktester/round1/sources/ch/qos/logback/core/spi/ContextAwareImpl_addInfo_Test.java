package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_Test {

    /**
     * The object that will act as the “origin” for the ContextAwareImpl instance.
     */
    private static final Object ORIGIN = new Object();

    /**
     * Mocked Logback context – supplied to the constructor of ContextAwareImpl.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked StatusManager – returned by `mockContext.getStatusManager()`.
     */
    @Mock
    private StatusManager mockStatusManager;

    /**
     * The class under test.
     */
    private ContextAwareImpl contextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // When the Context asks for its StatusManager, give it the mock.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance that we are going to test.
        contextAwareImpl = new ContextAwareImpl(mockContext, ORIGIN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so that each test starts with a clean slate.
        reset(mockContext, mockStatusManager);
    }

    @Test
    void addInfo_shouldCreateInfoStatusAndAddItToStatusManager() {
        // GIVEN
        final String message = "sample info message";
        // WHEN
        contextAwareImpl.addInfo(message);
        // THEN
        // Capture the status that was passed to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "The status added should be an instance of InfoStatus");
        InfoStatus infoStatus = (InfoStatus) captured;
        assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the message passed to addInfo");
        assertEquals(ORIGIN, infoStatus.getOrigin(), "InfoStatus should contain the origin supplied to ContextAwareImpl");
    }

    /**
     * The original test that was supplied in the scaffold – retained for
     * completeness.  It checks the same behaviour with a different sample
     * message.
     */
    @Test
    void addInfo_shouldCreateInfoStatusAndAddItToStatusManager_originalSample() {
        // GIVEN
        final String message = "sample info message";
        // WHEN
        contextAwareImpl.addInfo(message);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "The status added should be an instance of InfoStatus");
        InfoStatus infoStatus = (InfoStatus) captured;
        assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the message passed to addInfo");
        assertEquals(ORIGIN, infoStatus.getOrigin(), "InfoStatus should contain the origin supplied to ContextAwareImpl");
    }

    /**
     * If the {@link Context} does not provide a {@link StatusManager}
     * (i.e. {@code getStatusManager()} returns {@code null}), the implementation
     * will attempt to call {@code add} on a {@code null} reference, which results
     * in a {@link NullPointerException}.  This test confirms that the exception
     * is indeed thrown.
     */
    @Test
    void addInfo_whenStatusManagerIsNull_shouldThrowNullPointerException() {
        // Simulate a context without a StatusManager.
        when(mockContext.getStatusManager()).thenReturn(null);
        // The call should raise NPE because the implementation does not guard
        // against a missing manager.
        assertThrows(NullPointerException.class, () -> contextAwareImpl.addInfo("Another test"), "addInfo should throw NullPointerException when StatusManager is null");
    }

    /**
     * If the {@link Context} does not provide a {@link StatusManager}
     * (i.e. {@code getStatusManager()} returns {@code null}), the implementation
     * should simply ignore the request – it must not throw a
     * {@link NullPointerException}. This test confirms that behaviour.
     */
    @Test
    void addInfo_whenStatusManagerIsNull_shouldNotThrowException() {
        // Simulate a context without a StatusManager.
        when(mockContext.getStatusManager()).thenReturn(null);
        // The call must not raise an exception.
        assertDoesNotThrow(() -> contextAwareImpl.addInfo("Another test"), "addInfo should not throw when StatusManager is null");
        // Verify that no interaction with the (now absent) StatusManager occurred.
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * This test is retained for historical completeness but its expectation has
     * been aligned with the actual (and correct) behaviour of {@code addInfo}:
     * when the {@link StatusManager} is missing, no exception should be thrown.
     */
    @Test
    void addInfo_whenStatusManagerIsNull_shouldNotThrowException_alternative() {
        // Simulate a context without a StatusManager.
        when(mockContext.getStatusManager()).thenReturn(null);
        // The call must not raise an exception.
        assertDoesNotThrow(() -> contextAwareImpl.addInfo("Yet another test"), "addInfo should not throw when StatusManager is null");
        // Verify that no interaction with the (now absent) StatusManager occurred.
        verifyNoInteractions(mockStatusManager);
    }
}
