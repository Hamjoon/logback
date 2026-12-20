package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_2_Test {

    private ContextAwareBase contextAwareBase;

    @BeforeEach
    void setupBeforeEach() {
        // Use a spy so we can verify the protected addStatus call while still
        // executing the real implementation of addInfo().
        contextAwareBase = spy(new ContextAwareBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test
        contextAwareBase = null;
    }

    /**
     * Sets the protected final {@code declaredOrigin} field via reflection.
     *
     * @param origin the object to be used as declared origin (may be {@code null})
     */
    private void setDeclaredOrigin(Object origin) {
        try {
            Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
            f.setAccessible(true);
            f.set(contextAwareBase, origin);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// normal case: both non‑null
        Arguments.of("Test message", new IllegalArgumentException("bad arg")), // message null, throwable non‑null
        Arguments.of(null, new RuntimeException("runtime")), // message non‑null, throwable null
        Arguments.of("Only message", null), // both null
        Arguments.of(null, null));
    }

    @Test
    void addInfo_withMessageAndThrowable_addsInfoStatus() {
        // GIVEN
        String testMessage = "sample info message";
        RuntimeException testException = new RuntimeException("sample cause");
        // WHEN
        contextAwareBase.addInfo(testMessage, testException);
        // THEN
        // Capture the Status passed to addStatus
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        // Verify that the captured status is an InfoStatus with correct content
        assertTrue(capturedStatus instanceof InfoStatus, "The status added should be an instance of InfoStatus");
        assertEquals(testMessage, capturedStatus.getMessage(), "InfoStatus should contain the original message");
        assertEquals(testException, capturedStatus.getThrowable(), "InfoStatus should contain the original throwable");
        assertEquals(contextAwareBase, capturedStatus.getOrigin(), "InfoStatus origin should be the ContextAwareBase instance");
    }

    @Test
    void addInfo_withNullThrowable_addsInfoStatusWithNullThrowable() {
        // GIVEN
        String testMessage = "info without throwable";
        // WHEN
        contextAwareBase.addInfo(testMessage, null);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof InfoStatus, "The status added should be an instance of InfoStatus");
        assertEquals(testMessage, capturedStatus.getMessage(), "InfoStatus should contain the original message");
        assertNull(capturedStatus.getThrowable(), "InfoStatus throwable should be null when passed null");
        assertEquals(contextAwareBase, capturedStatus.getOrigin(), "InfoStatus origin should be the ContextAwareBase instance");
    }

    @ParameterizedTest(name = "{index}: msg={0}, ex={1}")
    @MethodSource("basicFunctionalityProvider")
    void addInfo_basicFunctionality(String msg, Throwable ex) {
        // WHEN
        contextAwareBase.addInfo(msg, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Status should be an InfoStatus");
        assertEquals(msg, status.getMessage(), "Message should be passed through");
        assertEquals(ex, status.getThrowable(), "Throwable should be passed through");
        assertEquals(contextAwareBase, status.getOrigin(), "Origin should be the ContextAwareBase instance (default declaredOrigin)");
    }

    @Test
    void addInfo_customDeclaredOrigin_isPropagated() {
        // GIVEN
        String customOrigin = "myOrigin";
        setDeclaredOrigin(customOrigin);
        String msg = "Origin test";
        IllegalStateException ex = new IllegalStateException("state");
        // WHEN
        contextAwareBase.addInfo(msg, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Status should be an InfoStatus");
        assertEquals(msg, status.getMessage());
        assertEquals(ex, status.getThrowable());
        assertEquals(customOrigin, status.getOrigin(), "Origin should be the custom declaredOrigin set via reflection");
    }

    @Test
    void addInfo_nullDeclaredOrigin_isHandledGracefully() {
        // GIVEN
        // explicit null origin
        setDeclaredOrigin(null);
        String msg = "Null origin";
        // throwable also null
        // WHEN
        contextAwareBase.addInfo(msg, null);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus);
        assertEquals(msg, status.getMessage());
        assertNull(status.getThrowable());
        assertNull(status.getOrigin(), "When declaredOrigin is null the origin of the status should be null");
    }

    @Test
    void addInfo_withoutStatusManager_completesWithoutException() {
        // GIVEN
        // Stub getStatusManager() to return null – the real addStatus should become a no‑op.
        doReturn(null).when(contextAwareBase).getStatusManager();
        // WHEN / THEN – no exception should be thrown
        assertDoesNotThrow(() -> contextAwareBase.addInfo("No manager", new RuntimeException("oops")));
        // Verify that addStatus was still invoked (the method itself does not guard against null manager)
        verify(contextAwareBase, times(1)).addStatus(any(Status.class));
    }

    @Test
    void addInfo_veryLongMessageWithSpecialChars_isPreserved() {
        // GIVEN
        String longMessage = "A".repeat(5000) + "\n\tUnicode: \u2603";
        // WHEN
        contextAwareBase.addInfo(longMessage, null);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus);
        assertEquals(longMessage, status.getMessage(), "The long message with newline, tab and Unicode should be stored unchanged");
        assertNull(status.getThrowable());
    }

    @Test
    void addInfo_emptyStringMessage_isHandledDistinctFromNull() {
        // GIVEN
        String empty = "";
        Exception ex = new Exception("empty message test");
        // WHEN
        contextAwareBase.addInfo(empty, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus);
        assertEquals(empty, status.getMessage(), "Empty string should be preserved (different from null)");
        assertEquals(ex, status.getThrowable());
    }

    @Test
    void addInfo_multipleCalls_createDistinctStatusObjects() {
        // FIRST CALL
        IllegalArgumentException firstEx = new IllegalArgumentException("first");
        contextAwareBase.addInfo("first call", firstEx);
        // SECOND CALL
        IllegalArgumentException secondEx = new IllegalArgumentException("second");
        contextAwareBase.addInfo("second call", secondEx);
        // Capture both Status objects
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareBase, times(2)).addStatus(captor.capture());
        // Two captured statuses should be different instances with their own data
        Status firstStatus = captor.getAllValues().get(0);
        Status secondStatus = captor.getAllValues().get(1);
        assertNotSame(firstStatus, secondStatus, "Each invocation should create a new InfoStatus instance");
        assertEquals("first call", firstStatus.getMessage());
        assertEquals(firstEx, firstStatus.getThrowable());
        assertEquals("second call", secondStatus.getMessage());
        assertEquals(secondEx, secondStatus.getThrowable());
    }

    @Test
    void addInfo_statusManagerThrows_exceptionPropagates() {
        // GIVEN
        RuntimeException managerFailure = new RuntimeException("Status manager failure");
        StatusManager failingManager = mock(StatusManager.class);
        // Simulate failure when add(Status) is called
        doThrow(managerFailure).when(failingManager).add(any(Status.class));
        // Spy on contextAwareBase to return the failing manager
        doReturn(failingManager).when(contextAwareBase).getStatusManager();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAwareBase.addInfo("test message", new RuntimeException("test throwable")), "Exception from StatusManager.add should propagate");
        assertSame(managerFailure, thrown, "The propagated exception should be the one thrown by the manager");
    }
}
