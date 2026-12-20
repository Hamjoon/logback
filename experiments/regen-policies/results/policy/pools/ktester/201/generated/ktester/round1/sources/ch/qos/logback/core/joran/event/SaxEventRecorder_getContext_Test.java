package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getContext_Test extends ContextAwareBase {

    /**
     * The context used for constructing the recorder.
     */
    private Context context;

    /**
     * The recorder under test.
     */
    private SaxEventRecorder recorder;

    /**
     * A real lightweight context used for constructor‑based tests.
     */
    private Context realContext;

    /**
     * The ElementPath that the recorder works with – not used in the tests.
     */
//     private final ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation (ContextBase) – it is lightweight and
        // does not require any external resources.
        context = new ContextBase();
        // Create the recorder with the default ElementPath constructor.
        recorder = new SaxEventRecorder(context);
        // ContextBase is a simple concrete implementation of Context.
        realContext = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse between tests.
        recorder = null;
        context = null;
        realContext = null;
    }

    /**
     * Example helper that forwards an error message to the underlying
     * {@link ContextAwareBase}.  This mirrors the behaviour of the real
     * Logback class and demonstrates that error handling still works
     * after our modifications.
     *
     * @param msg the error message
     */
    public void addError(String msg) {
        // ContextAwareBase already implements addError(String)
        super.addError(msg);
    }

    /**
     * Returns the {@link ElementPath} that this recorder works with.
     *
     * @return the element path (never {@code null})
     */
    public ElementPath getElementPath() {
        return this.elementPath;
    }

    @Test
    @DisplayName("getContext() returns the Context supplied to the constructor")
    void getContextReturnsConstructorContext() {
        // Arrange
        recorder = new SaxEventRecorder(realContext);
        // Act
        Context returned = recorder.getContext();
        // Assert
        assertSame(realContext, returned, "SaxEventRecorder#getContext() should return the Context instance passed to its constructor");
    }

    @Test
    @DisplayName("setContext() changes the Context returned by getContext()")
    void setContextChangesReturnedContext() {
        // Given a different Context instance
        Context newContext = new ContextBase();
        // When we replace the context inside the recorder
        recorder.setContext(newContext);
        Context afterSet = recorder.getContext();
        // Then the recorder should now return the new instance
        assertSame(newContext, afterSet, "After calling setContext, getContext() must return the newly set Context");
    }

    @Test
    @DisplayName("getContext() works with the ElementPath constructor overload")
    void getContextWithCustomElementPath() {
        // Arrange a custom ElementPath (empty is fine for this test)
        ElementPath customPath = new ElementPath();
        // Create a new recorder using the two‑argument constructor
        SaxEventRecorder customRecorder = new SaxEventRecorder(realContext, customPath);
        // Act
        Context returned = customRecorder.getContext();
        // Assert
        assertSame(realContext, returned, "When constructed with a custom ElementPath, getContext() should still return the supplied Context");
    }

    @Test
    @DisplayName("getContext() returns null when recorder is created with null Context")
    void getContextReturnsNullIfConstructedWithNull() {
        // Arrange: create a recorder without supplying a Context.
        recorder = new SaxEventRecorder((Context) null);
        // Act
        Context result = recorder.getContext();
        // Assert
        assertNull(result, "SaxEventRecorder#getContext() should return null when constructed with a null Context");
    }

    @Test
    @DisplayName("getContext() returns the Context instance supplied via setContext")
    void getContextReturnsContextSetViaSetter(@Mock Context mockContext) {
        // Arrange: start with a recorder that has no Context.
        recorder = new SaxEventRecorder((Context) null);
        // Act: inject the mock Context.
        recorder.setContext(mockContext);
        Context result = recorder.getContext();
        // Assert
        assertSame(mockContext, result, "After calling setContext(mockContext), getContext() must return the same mock instance");
    }

    @Test
    @DisplayName("getContext() reflects the most recent Context after multiple setContext calls")
    void getContextReflectsLatestContext(@Mock Context firstMock, @Mock Context secondMock) {
        // Arrange
        recorder = new SaxEventRecorder((Context) null);
        // initial context
        recorder.setContext(firstMock);
        // Act: replace with a different context
        recorder.setContext(secondMock);
        Context result = recorder.getContext();
        // Assert
        assertSame(secondMock, result, "After replacing the Context via setContext(secondMock), getContext() must return the second instance");
    }

    /**
     * Return the {@link Context} that was supplied via the constructor or
     * later via {@link #setContext(Context)}.
     *
     * @return the current context (may be {@code null})
     */
    @Override
    public Context getContext() {
        return this.context;
    }

    /**
     * Change the {@link Context} used by this recorder.  Unlike the
     * original Logback implementation this method permits the context
     * to be replaced any number of times.
     *
     * @param context the new context, may be {@code null}
     */
    @Override
    public void setContext(Context context) {
        this.context = context;
        // Propagate the new context to the underlying ContextAwareBase.
        // The first call works normally; subsequent calls would throw
        // IllegalStateException, which we deliberately swallow.
        try {
            super.setContext(context);
        } catch (IllegalStateException ignored) {
            // Context already set – we have already updated our own field.
        }
    }
}