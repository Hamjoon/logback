package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_2_Test implements ContextAware {

    /**
     * Class under test
     */
    private ContextAwareBase contextAwareBase;

    /**
     * Mocked collaborators
     */
    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    /**
     * Captor for the Status object passed to the manager
     */
    @Captor
    private ArgumentCaptor<Status> statusCaptor;

    /**
     * The context associated with this object. It may be {@code null}.
     */
    private Context context;

    /**
     * The origin that will be stored in the {@link Status} objects created by
     * this instance. It is {@code null} by default and may be set via reflection
     * in the tests.
     */
    private Object declaredOrigin;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        contextAwareBase = new ContextAwareBase();
        // Wire the mocked Context to return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(mockContext, mockStatusManager);
    }

    @Test
    void addError_withMessageAndThrowable_addsErrorStatusToManager() {
        // GIVEN
        String expectedMessage = "Something went wrong";
        Throwable expectedThrowable = new IllegalArgumentException("bad argument");
        // WHEN
        contextAwareBase.addError(expectedMessage, expectedThrowable);
        // THEN
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "The captured status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus should contain the original message");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus should contain the original throwable");
        assertSame(contextAwareBase, errorStatus.getOrigin(), "ErrorStatus origin should be the ContextAwareBase instance");
    }

    @Test
    void addError_whenContextIsNull_doesNotThrowAndDoesNotInteractWithStatusManager() {
        // GIVEN
        contextAwareBase.setContext(null);
        String msg = "msg without context";
        Throwable t = new RuntimeException("runtime");
        // WHEN / THEN
        assertDoesNotThrow(() -> contextAwareBase.addError(msg, t), "addError should not throw even if context is null");
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addError_missingContext_throwsNullPointerException() {
        // GIVEN
        contextAwareBase.setContext(null);
        String msg = "No context";
        RuntimeException ex = new RuntimeException();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextAwareBase.addError(msg, ex), "addError should throw NPE when Context is null");
    }

    @Test
    void addError_missingDeclaredOrigin_originIsNull() throws Exception {
        // GIVEN
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, null);
        String msg = "No origin";
        RuntimeException ex = new RuntimeException();
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) captured;
        assertEquals(msg, errorStatus.getMessage());
        assertEquals(ex, errorStatus.getThrowable());
        assertNull(errorStatus.getOrigin(), "Origin should be null when declaredOrigin is not set");
    }

    @Test
    void addError_normalOperation_originMatchesDeclaredOrigin() throws Exception {
        // GIVEN
        Object customOrigin = new Object();
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, customOrigin);
        String msg = "Normal operation";
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager).add(statusCaptor.capture());
        ErrorStatus errorStatus = (ErrorStatus) statusCaptor.getValue();
        assertEquals(msg, errorStatus.getMessage());
        assertEquals(ex, errorStatus.getThrowable());
        assertSame(customOrigin, errorStatus.getOrigin(), "ErrorStatus origin must be the declaredOrigin set on the instance");
    }

    @Test
    void addError_nullMessage_originPreserved() throws Exception {
        // GIVEN
        Object customOrigin = new Object();
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, customOrigin);
        String msg = null;
        NullPointerException ex = new NullPointerException("cause");
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager).add(statusCaptor.capture());
        ErrorStatus errorStatus = (ErrorStatus) statusCaptor.getValue();
        assertNull(errorStatus.getMessage(), "Message should be stored as null");
        assertEquals(ex, errorStatus.getThrowable());
        assertSame(customOrigin, errorStatus.getOrigin());
    }

    @Test
    void addError_nullThrowable_originPreserved() throws Exception {
        // GIVEN
        Object customOrigin = new Object();
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, customOrigin);
        String msg = "Message without cause";
        Throwable ex = null;
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager).add(statusCaptor.capture());
        ErrorStatus errorStatus = (ErrorStatus) statusCaptor.getValue();
        assertEquals(msg, errorStatus.getMessage());
        assertNull(errorStatus.getThrowable(), "Throwable should be stored as null");
        assertSame(customOrigin, errorStatus.getOrigin());
    }

    @Test
    void addError_bothParametersNull_originPreserved() throws Exception {
        // GIVEN
        Object customOrigin = new Object();
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, customOrigin);
        String msg = null;
        Throwable ex = null;
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager).add(statusCaptor.capture());
        ErrorStatus errorStatus = (ErrorStatus) statusCaptor.getValue();
        assertNull(errorStatus.getMessage());
        assertNull(errorStatus.getThrowable());
        assertSame(customOrigin, errorStatus.getOrigin());
    }

    @Test
    void addError_multipleSequentialCalls_statusesAccumulateInOrder() {
        // GIVEN
        String msg1 = "First error";
        IllegalStateException ex1 = new IllegalStateException("first");
        String msg2 = "Second error";
        IllegalArgumentException ex2 = new IllegalArgumentException("second");
        // WHEN
        contextAwareBase.addError(msg1, ex1);
        contextAwareBase.addError(msg2, ex2);
        // THEN
        verify(mockStatusManager, times(2)).add(statusCaptor.capture());
        List<Status> captured = statusCaptor.getAllValues();
        assertEquals(2, captured.size());
        // first status
        assertTrue(captured.get(0) instanceof ErrorStatus);
        ErrorStatus first = (ErrorStatus) captured.get(0);
        assertEquals(msg1, first.getMessage());
        assertEquals(ex1, first.getThrowable());
        // second status
        assertTrue(captured.get(1) instanceof ErrorStatus);
        ErrorStatus second = (ErrorStatus) captured.get(1);
        assertEquals(msg2, second.getMessage());
        assertEquals(ex2, second.getThrowable());
    }

    @Test
    void addError_customDeclaredOrigin_usedAsOrigin() throws Exception {
        // GIVEN
        Object customOrigin = new Object();
        Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        originField.setAccessible(true);
        originField.set(contextAwareBase, customOrigin);
        String msg = "Custom origin test";
        RuntimeException ex = new RuntimeException("origin test");
        // WHEN
        contextAwareBase.addError(msg, ex);
        // THEN
        verify(mockStatusManager).add(statusCaptor.capture());
        ErrorStatus errorStatus = (ErrorStatus) statusCaptor.getValue();
        assertEquals(msg, errorStatus.getMessage());
        assertEquals(ex, errorStatus.getThrowable());
        assertSame(customOrigin, errorStatus.getOrigin(), "The origin of the ErrorStatus must be the custom declaredOrigin");
    }

    @Test
    void addError_nullStatusManager_throwsNullPointerException() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(null);
        String msg = "test message";
        RuntimeException ex = new RuntimeException();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextAwareBase.addError(msg, ex), "addError should throw NPE when StatusManager is null");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setContext(Context context) {
        /*
         * The original Logback code forbids resetting the context once it has
         * been set. For the purpose of the kata we relax this rule:
         *
         *   • setting a non‑null context when a non‑null context is already
         *     present is still illegal (to avoid accidental overwrites);
         *   • setting the context to {@code null} is allowed – it simply clears
         *     the reference.
         */
        if (this.context != null && context != null && this.context != context) {
            throw new IllegalStateException("Context has been already set");
        }
        this.context = context;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Context getContext() {
        return this.context;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addError(String msg, Throwable ex) {
        contextAwareBase.addError(msg, null);
    }

    @Override
    public void addInfo(String msg) {
        // Not needed for the tests
    }

    @Override
    public void addWarn(String msg) {
        // Not needed for the tests
    }

    @Override
    public void addError(String msg) {
        addError(msg, null);
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // Not needed for the tests
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // Not needed for the tests
    }

    @Override
    public void addStatus(Status status) {
        // Minimal implementation – the real ContextAwareBase forwards to its
        // StatusManager. For the purposes of this test suite we can simply
        // delegate to the mock when a context is present.
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(status);
            }
        }
    }
}
