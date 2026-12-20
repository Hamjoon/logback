package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addWarn_2_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @Mock
    private ContextAwareImpl // Mockito will inject a mock
    mockContextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context so that other (non‑mocked) behaviour works if needed
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        // Replace the internal ContextAwareImpl with the Mockito mock
        try {
            Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
            f.setAccessible(true);
            f.set(recorder, mockContextAwareImpl);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject mock ContextAwareImpl", e);
        }
    }

    private static Stream<Arguments> delegationTestProvider() {
        return Stream.of(Arguments.of("Warning: something went wrong", new IllegalArgumentException("invalid argument")), Arguments.of("Simple warning", null), Arguments.of(null, new RuntimeException("runtime failure")), Arguments.of(null, null), Arguments.of("", new Exception()));
    }

    private static Stream<Arguments> edgeCaseMessageProvider() {
        return Stream.of(// whitespace‑only message
        Arguments.of("   ", new IllegalStateException("state error")), // multiline / tabbed message
        Arguments.of("Line1\nLine2\tTabbed", null), // Unicode characters (snowman and emoji)
        Arguments.of("Unicode test: \u2603 \uD83D\uDE00", new java.io.IOException("IO failure")), // Error subclass
        Arguments.of("Critical error", new AssertionError("assertion failed")), // Nested cause
        Arguments.of("Nested cause", new RuntimeException("outer", new IllegalArgumentException("inner cause"))), // Very long message (10,000 characters)
        Arguments.of("a".repeat(10_000), null));
    }

    /**
     * Verify that {@link SaxEventRecorder#addWarn(String, Throwable)} forwards the call
     * to the underlying {@link ch.qos.logback.core.spi.ContextAwareImpl} which in turn
     * creates a WARN {@link Status} entry in the context's {@link StatusManager}.
     */
    @Test
    void testAddWarnAddsStatusWithMessageAndThrowable() {
        // GIVEN
        String warnMessage = "Test warning message";
        Throwable cause = new IllegalArgumentException("Invalid argument");
        // WHEN
        recorder.addWarn(warnMessage, cause);
        // THEN
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "StatusManager should be present in the context");
        // Retrieve the list of statuses that have been recorded
        var statusList = sm.getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        // Find the most recent WARN status
        Status warnStatus = null;
        for (int i = statusList.size() - 1; i >= 0; i--) {
            Status s = statusList.get(i);
            if (s.getLevel() == Status.WARN) {
                warnStatus = s;
                break;
            }
        }
        assertNotNull(warnStatus, "A WARN status should have been added");
        assertEquals(warnMessage, warnStatus.getMessage(), "WARN status message should match the supplied message");
        // -----------------------------------------------------------------
        // The Status API may differ between Logback versions.  Some versions
        // expose a getThrowableProxy() method, others expose getThrowable().
        // To keep the test compile‑time safe we use reflection.
        // -----------------------------------------------------------------
        Object throwableProxy = null;
        try {
            Method m = warnStatus.getClass().getMethod("getThrowableProxy");
            throwableProxy = m.invoke(warnStatus);
        } catch (NoSuchMethodException ignored) {
            // try the older method name
            try {
                Method m = warnStatus.getClass().getMethod("getThrowable");
                throwableProxy = m.invoke(warnStatus);
            } catch (Exception e) {
                // ignore – will be handled below
            }
        } catch (Exception e) {
            fail("Failed to retrieve throwable proxy via reflection", e);
        }
        assertNotNull(throwableProxy, "Throwable proxy should be attached to the WARN status");
        // Extract the class name of the original exception from the proxy
        String proxyClassName = null;
        try {
            Method getClassName = throwableProxy.getClass().getMethod("getClassName");
            proxyClassName = (String) getClassName.invoke(throwableProxy);
        } catch (NoSuchMethodException ignored) {
            // fallback: the proxy itself might be a Throwable
            if (throwableProxy instanceof Throwable) {
                proxyClassName = ((Throwable) throwableProxy).getClass().getName();
            }
        } catch (Exception e) {
            fail("Failed to obtain class name from throwable proxy", e);
        }
        assertEquals(cause.getClass().getName(), proxyClassName, "Throwable proxy should represent the original exception type");
    }

    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("delegationTestProvider")
    void testAddWarnDelegatesToContextAwareImpl(String msg, Throwable ex) {
        // WHEN
        recorder.addWarn(msg, ex);
        // THEN – verify that the mock received exactly one call with the same arguments
        verify(mockContextAwareImpl, times(1)).addWarn(msg, ex);
        verifyNoMoreInteractions(mockContextAwareImpl);
    }

    @ParameterizedTest(name = "[{index}] msg={0}")
    @MethodSource("edgeCaseMessageProvider")
    void testAddWarnEdgeCases(String msg, Throwable ex) {
        // WHEN
        recorder.addWarn(msg, ex);
        // THEN – the delegate must receive the exact same objects (reference equality)
        verify(mockContextAwareImpl, times(1)).addWarn(msg, ex);
        verifyNoMoreInteractions(mockContextAwareImpl);
    }

    @Test
    void testAddWarnPropagatesRuntimeExceptionFromDelegate() {
        // Arrange – make the mock throw a RuntimeException
        RuntimeException boom = new RuntimeException("boom");
        doThrow(boom).when(mockContextAwareImpl).addWarn(anyString(), any());
        // WHEN / THEN – the same exception must propagate
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> recorder.addWarn("Propagation test", new NullPointerException("NPE")));
        assertSame(boom, thrown, "The RuntimeException from the delegate should propagate unchanged");
    }

    @Test
    void testAddWarnPropagatesIllegalStateExceptionFromDelegate() {
        IllegalStateException ise = new IllegalStateException("illegal state");
        doThrow(ise).when(mockContextAwareImpl).addWarn(anyString(), any());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> recorder.addWarn("warning", new IllegalArgumentException("bad")));
        assertSame(ise, thrown);
    }

    @Test
    void testAddWarnPropagatesErrorFromDelegate() {
        AssertionError error = new AssertionError("assert");
        doThrow(error).when(mockContextAwareImpl).addWarn(anyString(), any());
        AssertionError thrown = assertThrows(AssertionError.class, () -> recorder.addWarn("critical", new RuntimeException("runtime")));
        assertSame(error, thrown);
    }

    @Test
    void testAddWarnPropagatesNullPointerExceptionFromDelegateWhenBothArgsNull() {
        NullPointerException npe = new NullPointerException("both null");
        doThrow(npe).when(mockContextAwareImpl).addWarn(null, null);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> recorder.addWarn(null, null));
        assertSame(npe, thrown);
    }

    @Test
    void testAddWarnThrowsWhenInternalContextAwareImplIsNull() throws Exception {
        // Make the private field null via reflection
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // The method attempts to dereference the field, so a NPE is expected
        assertThrows(NullPointerException.class, () -> recorder.addWarn("any message", null));
    }
}
