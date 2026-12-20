package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_setContext_Test {

    private ContextAwareBase contextAware;

    /**
     * Minimal concrete {@link Context} implementation used only for testing.
     * The real Logback library provides several implementations; we only need
     * a simple one that can be instantiated.
     */
//     private static class ContextBase implements Context {

        // Implement only the methods required by the interface with no‑op behaviour.
        // The full Context API is large; for these tests we don't need any functionality.
        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public void putObject(String key, Object value) {
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

//         @Override
//         public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {
//         }

//         @Override
//         public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {
//         }

//         @Override
//         public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {
//         }

//         @Override
//         public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

//         @Override
//         public void register(Object obj) {
//         }

//         @Override
//         public void deregister(Object obj) {
//         }

//         @Override
//         public void addStatus(Status status) {
//         }

//         @Override
//         public void addInfo(String msg) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//         }

//         @Override
//         public void addWarn(String msg) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String errorCodeDescription) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String errorCodeDescription, String loggerName) {
//         }

//         @Override
//         public void addInfo(String msg, int infoCode) {
//         }

//         @Override
//         public void addInfo(String msg, int infoCode, String loggerName) {
//         }

//         @Override
//         public void addWarn(String msg, int warnCode) {
//         }

//         @Override
//         public void addWarn(String msg, int warnCode, String loggerName) {
//         }

//         @Override
//         public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {
//         }

//         @Override
//         public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {
//         }

//         @Override
//         public void addInfo(String msg, int infoCode, String loggerName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String errorCodeDescription, String loggerName, String callerData) {
//         }

//         @Override
//         public void addInfo(String msg, int infoCode, String loggerName, String callerData) {
//         }

//         @Override
//         public void addWarn(String msg, int warnCode, String loggerName, String callerData) {
//         }

//         @Override
//         public void addStatus(Status status, String callerData) {
//         }

//         @Override
//         public void addInfo(String msg, String loggerName) {
//         }

//         @Override
//         public void addWarn(String msg, String loggerName) {
//         }

//         @Override
//         public void addError(String msg, String loggerName) {
//         }

//         @Override
//         public void addInfo(String msg, String loggerName, String callerData) {
//         }

//         @Override
//         public void addWarn(String msg, String loggerName, String callerData) {
//         }

//         @Override
//         public void addError(String msg, String loggerName, String callerData) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, String loggerName) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, String loggerName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, String loggerName) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, String loggerName, String callerData) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, String loggerName, String callerData) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, String loggerName, String callerData) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode, String loggerName) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode, String loggerName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String loggerName) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode, String loggerName, String callerData) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode, String loggerName, String callerData) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String loggerName, String callerData) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode, String loggerName, String callerData, String threadName) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode, String loggerName, String callerData, String threadName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String loggerName, String callerData, String threadName) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode, String loggerName, String callerData, String threadName, String loggerContextName) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode, String loggerName, String callerData, String threadName, String loggerContextName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String loggerName, String callerData, String threadName, String loggerContextName) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, int infoCode, String loggerName, String callerData, String threadName, String loggerContextName, String callerClassName) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, int warnCode, String loggerName, String callerData, String threadName, String loggerContextName, String callerClassName) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, int errorCode, String loggerName, String callerData, String threadName, String loggerContextName, String callerClassName) {
//         }
        // The rest of the methods are omitted for brevity – they are not used in these tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        contextAware = new ContextAwareBase();
    }

    /**
     * Supplies the argument matrix for {@link #setContext_variousScenarios}.
     *
     * <p>Two distinct mock {@link Context} instances are created – {@code mockA}
     * and {@code mockB}. They are used to represent different context objects.
     */
    private static Stream<Arguments> setContextProvider() {
        Context mockA = mock(Context.class);
        Context mockB = mock(Context.class);
        return Stream.of(// 1. internal null, set non‑null A → no exception, stored = A
        Arguments.of(null, mockA, null, "When internal context is null, setting a non‑null Context should store it"), // 2. internal null, set null → no exception, stored remains null
        Arguments.of(null, null, null, "When internal context is null, setting null should keep it null"), // 3. internal A, set same A → no exception, unchanged
        Arguments.of(mockA, mockA, null, "Setting the same Context instance again must be a no‑op"), // 4. internal A, set different B → IllegalStateException
        Arguments.of(mockA, mockB, IllegalStateException.class, "Setting a different Context after one is already stored must fail"), // 5. internal A, set null → IllegalStateException
        Arguments.of(mockA, null, IllegalStateException.class, "Setting null after a non‑null Context is stored must fail"));
    }

//     @Test
//     void setContext_firstTime_assignsContext() {
//         // given
//         // real minimal implementation
//         Context ctx = new ContextBase();
//         // when
//         contextAware.setContext(ctx);
//         // then
//         assertSame(ctx, contextAware.getContext(), "Context should be stored after first setContext call");
//     }

//     @Test
//     void setContext_sameContext_multipleCalls_doNotThrow() {
//         // given
//         Context ctx = new ContextBase();
//         contextAware.setContext(ctx);
//         // when / then
//         assertDoesNotThrow(() -> contextAware.setContext(ctx), "Calling setContext with the same instance should be a no‑op and not throw");
//         assertSame(ctx, contextAware.getContext(), "Context should remain unchanged after re‑setting the same instance");
//     }

//     @Test
//     void setContext_differentContext_throwsIllegalStateException() {
//         // given
//         Context first = new ContextBase();
//         Context second = new ContextBase();
//         contextAware.setContext(first);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(second), "Setting a different Context after one has already been set must throw");
//         assertEquals("Context has been already set", ex.getMessage());
//     }

    /**
     * Parameterised test that exercises all combinations described in the JSON
     * test cases. Each argument set contains:
     *
     * <ul>
     *   <li>initialContext – the context already stored in the instance (may be {@code null}).</li>
     *   <li>newContext – the argument passed to {@code setContext}.</li>
     *   <li>expectedException – {@code null} if no exception is expected, otherwise the expected exception class.</li>
     *   <li>description – a human‑readable description used in assertion messages.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("setContextProvider")
    void setContext_variousScenarios(Context initialContext, Context newContext, Class<? extends Throwable> expectedException, String description) {
        // Pre‑condition: if an initial context is defined, store it first.
        if (initialContext != null) {
            contextAware.setContext(initialContext);
        }
        // Act & Assert
        if (expectedException != null) {
            Throwable ex = assertThrows(expectedException, () -> contextAware.setContext(newContext), description);
            assertEquals("Context has been already set", ex.getMessage(), "Exception message should match the contract");
        } else {
            assertDoesNotThrow(() -> contextAware.setContext(newContext), description);
            // Expected internal state after successful call.
            Context expectedStored = (initialContext != null) ? initialContext : newContext;
            assertSame(expectedStored, contextAware.getContext(), "Internal context should be as expected after setContext");
        }
    }
}