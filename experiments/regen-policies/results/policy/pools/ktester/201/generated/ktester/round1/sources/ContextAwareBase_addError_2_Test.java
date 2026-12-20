package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_2_Test {

    /**
     * The object under test – a spy so we can verify the call to {@code addStatus}.
     */
    private ContextAwareBase spyBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance using the default constructor and then spy it.
        ContextAwareBase realBase = new ContextAwareBase();
        spyBase = Mockito.spy(realBase);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid cross‑test interference.
        clearInvocations(spyBase);
    }

    private static Stream<Throwable> subclassThrowableProvider() {
        return Stream.of(new NullPointerException("null pointer"), new IllegalArgumentException("illegal argument"), new Exception("generic exception"));
    }

    @Test
    void addError_withMessageAndThrowable_createsErrorStatusAndAddsIt() {
        // GIVEN
        String expectedMessage = "something went wrong";
        RuntimeException expectedThrowable = new RuntimeException("root cause");
        // WHEN
        spyBase.addError(expectedMessage, expectedThrowable);
        // THEN
        // Capture the Status object that was passed to addStatus(...)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyBase, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "addError should create an ErrorStatus instance");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertSame(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus should contain the supplied throwable");
        assertSame(spyBase.getDeclaredOrigin(), errorStatus.getOrigin(), "ErrorStatus origin should be the declared origin of the ContextAwareBase instance");
    }

    @Test
    void addError_withNullThrowable_createsErrorStatusWithNullThrowable() {
        // GIVEN
        String expectedMessage = "message without exception";
        // WHEN
        spyBase.addError(expectedMessage, null);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyBase, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "addError should still create an ErrorStatus when throwable is null");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertNull(errorStatus.getThrowable(), "ErrorStatus throwable should be null when a null throwable is supplied");
        assertSame(spyBase.getDeclaredOrigin(), errorStatus.getOrigin(), "ErrorStatus origin should be the declared origin of the ContextAwareBase instance");
    }

    @Test
    void addError_withNullMessage_createsErrorStatusWithNullMessage() {
        // GIVEN
        RuntimeException ex = new RuntimeException("runtime cause");
        // WHEN
        spyBase.addError(null, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyBase, times(1)).addStatus(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Expected an ErrorStatus");
        ErrorStatus es = (ErrorStatus) captured;
        assertNull(es.getMessage(), "Message should be null when null is supplied");
        assertSame(ex, es.getThrowable(), "Throwable must be the supplied instance");
        assertSame(spyBase.getDeclaredOrigin(), es.getOrigin(), "Origin must be the declared origin of the instance");
    }

    @Test
    void addError_whenStatusManagerIsNull_doesNotThrowException() {
        // GIVEN
        // Force getStatusManager() to return null – make the stubbing lenient so that
        // Mockito does not treat it as “unnecessary”.
        Mockito.lenient().doReturn(null).when(spyBase).getStatusManager();
        // WHEN / THEN – the call must not throw any exception.
        assertDoesNotThrow(() -> spyBase.addError("any message", new Exception("test")));
        // Verify that addStatus was still invoked – the internal
        // implementation should safely handle a null StatusManager.
        verify(spyBase, times(1)).addStatus(any(Status.class));
    }

    @Test
    void addError_withNullDeclaredOrigin_createsErrorStatusWithNullOrigin() throws Exception {
        // GIVEN
        // Instead of fiddling with the private final field via reflection (which
        // is no longer possible on recent JDKs), stub the getter that exposes it.
        Mockito.lenient().doReturn(null).when(spyBase).getDeclaredOrigin();
        IllegalStateException ex = new IllegalStateException("state");
        // WHEN
        spyBase.addError("Null origin test", ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyBase, times(1)).addStatus(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Expected an ErrorStatus");
        ErrorStatus es = (ErrorStatus) captured;
        assertEquals("Null origin test", es.getMessage());
        assertSame(ex, es.getThrowable());
        assertNull(es.getOrigin(), "Origin should be null after we forced declaredOrigin to null");
    }

    @ParameterizedTest
    @MethodSource("subclassThrowableProvider")
    void addError_withSubclassThrowable_preservesThrowableInstance(Throwable throwable) {
        // GIVEN
        String msg = "Subclass throwable test";
        // WHEN
        spyBase.addError(msg, throwable);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyBase, times(1)).addStatus(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Expected an ErrorStatus");
        ErrorStatus es = (ErrorStatus) captured;
        assertEquals(msg, es.getMessage());
        assertSame(throwable, es.getThrowable(), "The throwable instance must be preserved unchanged");
        assertSame(spyBase.getDeclaredOrigin(), es.getOrigin(), "Origin should be the declared origin of the instance");
    }
}
