import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getContext_Test {

    /**
     * The context used to construct the recorder in the default case.
     */
    private Context defaultContext;

    /**
     * The recorder created with the default {@link ElementPath}.
     */
    private SaxEventRecorder recorderWithDefaultPath;

    /**
     * The context used for the recorder created with a custom {@link ElementPath}.
     */
    private Context customPathContext;

    /**
     * The recorder created with an explicit {@link ElementPath}.
     */
    private SaxEventRecorder recorderWithCustomPath;

    /**
     * Recorder created with a {@code null} context via the constructor – used to test the “never setContext” case.
     */
    private SaxEventRecorder recorderWithNullConstructorContext;

    /**
     * A mock {@link Context} supplied by Mockito.
     */
    @Mock
    private Context mockContext;

    /**
     * Another mock {@link Context} used for multi‑set tests.
     */
    @Mock
    private Context secondMockContext;

    @Nested
    @DisplayName("SaxEventRecorder.getContext() - basic functionality")
    class BasicFunctionality {

        @Test
        @DisplayName("setContext(mock) → getContext() returns the same mock")
        void setContext_returnsSameMock() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(mockContext);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertSame(mockContext, result, "After setContext(mockContext), getContext() should return that exact mock instance");
        }

        @Test
        @DisplayName("setContext(null) → getContext() returns null")
        void setContext_nullReturnsNull() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(null);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertNull(result, "When setContext(null) is called, getContext() must return null");
        }

        @Test
        @DisplayName("Never called setContext() → getContext() returns null")
        void neverSetContext_returnsNull() {
            // GIVEN – recorderWithNullConstructorContext was built with a null constructor argument
            // WHEN
            Context result = recorderWithNullConstructorContext.getContext();
            // THEN
            assertNull(result, "If setContext(...) has never been invoked, getContext() should return null");
        }
    }

    @Nested
    @DisplayName("SaxEventRecorder.getContext() - multiple setContext calls")
    class MultipleSetContextCalls {

        @Test
        @DisplayName("setContext(mock1) then setContext(mock2) → getContext() returns mock2")
        void laterSetContextOverridesPrevious() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(mockContext);
            recorder.setContext(secondMockContext);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertSame(secondMockContext, result, "The last setContext(...) call should overwrite any previous context");
        }

        @Test
        @DisplayName("setContext(mock) then setContext(null) → getContext() returns null")
        void setContextToNullClearsPrevious() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(mockContext);
            recorder.setContext(null);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertNull(result, "Setting the context to null after a non‑null context should clear the stored reference");
        }
    }

    @Nested
    @DisplayName("SaxEventRecorder.getContext() - context replacement with same instance")
    class SameInstanceReplacement {

        @Test
        @DisplayName("setContext(sameMock) twice → getContext() still returns that instance")
        void sameInstanceSetTwice() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(mockContext);
            // second call with identical instance
            recorder.setContext(mockContext);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertSame(mockContext, result, "Repeatedly setting the same Context instance must not change the returned reference");
        }
    }

    @Nested
    @DisplayName("SaxEventRecorder.getContext() - unaffected by other operations")
    class UnaffectedByOtherOperations {

        /**
         * An {@link InputStream} that throws {@link IOException} on any read.
         * Used to provoke a failure in {@code recordEvents(...)} without needing
         * real XML content.
         */
        private final InputStream failingInputStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced failure for testing");
            }
        };

        @Test
        @DisplayName("After setContext(mock), unrelated calls do not change the stored context")
        void otherOperationsDoNotAlterContext() {
            // GIVEN
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(mockContext);
            // invoke unrelated methods
            recorder.startDocument();
            try {
                recorder.recordEvents(failingInputStream);
            } catch (JoranException ignored) {
                // Expected – we only care that the context stays unchanged
            }
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertSame(mockContext, result, "Unrelated method invocations must not modify the Context stored by the recorder");
        }
    }

    @Nested
    @DisplayName("SaxEventRecorder.getContext() - custom Context implementation")
    class CustomContextImplementation {

        /**
         * A minimal custom {@link Context} implementation extending {@link ContextBase}.
         * No additional behaviour – we only need a distinct concrete class.
         */
        static class MyCustomContext extends ContextBase {
        }

        @Test
        @DisplayName("setContext(customContext) → getContext() returns the same custom instance")
        void customContextIsReturnedUnmodified() {
            // GIVEN
            MyCustomContext customContext = new MyCustomContext();
            SaxEventRecorder recorder = new SaxEventRecorder(((Context) (null)));
            recorder.setContext(customContext);
            // WHEN
            Context result = recorder.getContext();
            // THEN
            assertSame(customContext, result, "The recorder must return the exact custom Context implementation that was supplied");
        }
    }

    /**
     * A minimal custom {@link Context} implementation extending {@link ContextBase}.
     * No additional behaviour – we only need a distinct concrete class.
     */
    static class MyCustomContext extends ContextBase {
    }

    /**
     * A minimal custom {@link Context} implementation extending {@link ContextBase}.
     * No additional behaviour – we only need a distinct concrete class.
     */
//     static class MyCustomContext extends ContextBase {
    }

    @BeforeEach
    void setupBeforeEach() {
        // --- default constructor path -----------------------------------------
        defaultContext = new ContextBase();
        recorderWithDefaultPath = new SaxEventRecorder(defaultContext);
        // --- custom ElementPath constructor path -------------------------------
        customPathContext = new ContextBase();
        ElementPath customPath = new ElementPath();
        recorderWithCustomPath = new SaxEventRecorder(customPathContext, customPath);
        // --- constructor with null context (no setContext ever called) -------
        recorderWithNullConstructorContext = new SaxEventRecorder(((Context) (null)));
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly necessary but keeps the
        // test class tidy.
        defaultContext = null;
        recorderWithDefaultPath = null;
        customPathContext = null;
        recorderWithCustomPath = null;
    }

    @Test
    void getContext_returnsContextProvidedInConstructor_defaultPath() {
        // GIVEN – recorderWithDefaultPath already created in @BeforeEach
        // WHEN
        Context returned = recorderWithDefaultPath.getContext();
        // THEN
        assertSame(defaultContext, returned, "getContext() should return the Context supplied to the constructor");
    }

    @Test
    void getContext_returnsContextProvidedInConstructor_customPath() {
        // GIVEN – recorderWithCustomPath already created in @BeforeEach
        // WHEN
        Context returned = recorderWithCustomPath.getContext();
        // THEN
        assertSame(customPathContext, returned, "getContext() should return the Context supplied to the constructor even when a custom ElementPath is used");
    }

    @Test
    void getContext_reflectsContextAfterSetContext() {
        // GIVEN
        Context newContext = new ContextBase();
        recorderWithDefaultPath.setContext(newContext);
        // WHEN
        Context afterSet = recorderWithDefaultPath.getContext();
        // THEN
        assertSame(newContext, afterSet, "After calling setContext(...), getContext() must return the newly set Context");
    }
}