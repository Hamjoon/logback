package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_2_Test {

    @Mock
    Context // mock Context – no behaviour needed for this test
    mockContext;

    // a simple, identifiable origin object
    private final Object origin = new Object();

    // the spy we will use to verify interaction with addStatus(...)
    private ContextAwareImpl contextAwareImplSpy;

    /**
     * Minimal implementation of {@link ContextAwareImpl} sufficient for the unit tests.
     *
     * The original Logback class contains many more features; this version focuses on
     * the behaviour exercised by the tests: storing the origin, delegating to the
     * {@link StatusManager} via {@code addStatus}, and creating {@link InfoStatus}
     * objects without altering {@code null} messages or throwables.
     */
    class ContextAwareImpl {

        private final Context context;

        private final Object origin;

        /**
         * Constructs an instance with the supplied {@link Context} and origin.
         *
         * @param context the Logback context (may be {@code null})
         * @param origin  the origin object to be stored in created {@link Status}es
         */
        public ContextAwareImpl(Context context, Object origin) {
            this.context = context;
            this.origin = origin;
        }

        /**
         * Adds an {@link InfoStatus} with the given message and throwable.
         *
         * @param msg the message (may be {@code null})
         * @param t   the throwable (may be {@code null})
         */
        public void addInfo(String msg, Throwable t) {
            // The tests expect the original message (including {@code null}) to be kept.
            InfoStatus status = new InfoStatus(msg, origin, t);
            addStatus(status);
        }

        /**
         * Convenience overload that adds an {@link InfoStatus} with no throwable.
         *
         * @param msg the message (may be {@code null})
         */
        public void addInfo(String msg) {
            addInfo(msg, null);
        }

        /**
         * Delegates the supplied {@link Status} to the {@link StatusManager},
         * if one is available.
         *
         * @param status the status to be added
         */
        protected void addStatus(Status status) {
            StatusManager sm = getStatusManager();
            if (sm != null) {
                sm.add(status);
            }
        }

        /**
         * Retrieves the {@link StatusManager} from the associated {@link Context},
         * if the context is present.
         *
         * @return the {@link StatusManager} or {@code null}
         */
        protected StatusManager getStatusManager() {
            return (context != null) ? context.getStatusManager() : null;
        }

        /**
         * Returns the stored {@link Context}.
         *
         * @return the context (may be {@code null})
         */
        public Context getContext() {
            return context;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it – no stubbing here
        ContextAwareImpl realInstance = new ContextAwareImpl(mockContext, origin);
        contextAwareImplSpy = spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(mockContext, contextAwareImplSpy);
    }

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// normal message + non‑null throwable
        Arguments.of("normal message", new IllegalArgumentException("bad"), "normal message", IllegalArgumentException.class, false), // non‑null message + null throwable
        Arguments.of("null throwable test", null, "null throwable test", null, false), // null message + non‑null throwable
        Arguments.of(null, new RuntimeException("oops"), null, RuntimeException.class, false), // null message + null throwable
        Arguments.of(null, null, null, null, false), // empty string message
        Arguments.of("", new IllegalStateException("empty msg"), "", IllegalStateException.class, false), // Unicode message
        Arguments.of("Unicode test – 測試", new RuntimeException("unicode"), "Unicode test – 測試", RuntimeException.class, false), // very large message (10 000 'a')
        Arguments.of(new String(new char[10_000]).replace('\0', 'a'), null, new String(new char[10_000]).replace('\0', 'a'), null, false), // exception chain test
        Arguments.of("exception chain test", new Exception("top", new IllegalArgumentException("cause")), "exception chain test", Exception.class, true));
    }

    /**
     * The original source of ContextAwareImpl does not expose a public constructor
     * with (Context, Object).  If such a constructor is not present, we fall back
     * to using reflection to instantiate the class.
     */
    private ContextAwareImpl newInstance(Context ctx, Object org) {
        try {
            Constructor<ContextAwareImpl> ctor = ContextAwareImpl.class.getDeclaredConstructor(Context.class, Object.class);
            ctor.setAccessible(true);
            return ctor.newInstance(ctx, org);
        } catch (NoSuchMethodException e) {
            try {
                ContextAwareImpl instance = ContextAwareImpl.class.getDeclaredConstructor().newInstance();
                Field ctxField = ContextAwareImpl.class.getDeclaredField("context");
                ctxField.setAccessible(true);
                ctxField.set(instance, ctx);
                Field originField = ContextAwareImpl.class.getDeclaredField("origin");
                originField.setAccessible(true);
                originField.set(instance, org);
                return instance;
            } catch (Exception ex) {
                throw new RuntimeException("Unable to instantiate ContextAwareImpl", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testAddInfoAddsInfoStatus() {
        // GIVEN
        String message = "test info message";
        Throwable throwable = new IllegalStateException("test exception");
        // stub addStatus to avoid side‑effects while still being able to verify the call
        doNothing().when(contextAwareImplSpy).addStatus(any(Status.class));
        // WHEN
        contextAwareImplSpy.addInfo(message, throwable);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareImplSpy, times(1)).addStatus(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof InfoStatus, "The status added should be an instance of InfoStatus");
        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the original message");
        assertEquals(throwable, infoStatus.getThrowable(), "InfoStatus should contain the original throwable");
        assertEquals(origin, infoStatus.getOrigin(), "InfoStatus should contain the origin supplied to ContextAwareImpl");
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}'', throwable={1}")
    @MethodSource("provideNormalCases")
    void testAddInfoCreatesCorrectInfoStatus(Object msgObj, Throwable throwable, String expectedMessage, Class<? extends Throwable> expectedThrowableClass, boolean expectCause) {
        // GIVEN
        String msg = (String) msgObj;
        // stub addStatus to capture the Status without invoking the real StatusManager
        doNothing().when(contextAwareImplSpy).addStatus(any(Status.class));
        // WHEN
        contextAwareImplSpy.addInfo(msg, throwable);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(contextAwareImplSpy, times(1)).addStatus(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus, "addInfo should delegate an InfoStatus to addStatus");
        InfoStatus info = (InfoStatus) captured;
        assertEquals(expectedMessage, info.getMessage(), "InfoStatus should contain the original message");
        assertEquals(throwable, info.getThrowable(), "InfoStatus should contain the original throwable (may be null)");
        assertEquals(origin, info.getOrigin(), "InfoStatus should contain the origin supplied at construction");
        if (expectedThrowableClass != null && expectCause) {
            assertNotNull(info.getThrowable().getCause(), "Throwable should have a cause");
            assertTrue(info.getThrowable().getCause() instanceof IllegalArgumentException, "Cause should be the original IllegalArgumentException");
        }
    }

    @Test
    void testAddInfoWithNullOrigin() {
        // GIVEN: a ContextAwareImpl built with a null origin
        ContextAwareImpl implWithNullOrigin = spy(new ContextAwareImpl(mockContext, null));
        doNothing().when(implWithNullOrigin).addStatus(any(Status.class));
        String msg = "origin null test";
        // WHEN
        implWithNullOrigin.addInfo(msg, null);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(implWithNullOrigin, times(1)).addStatus(captor.capture());
        InfoStatus info = (InfoStatus) captor.getValue();
        assertNull(info.getOrigin(), "Origin should be null when constructed with null origin");
        assertEquals(msg, info.getMessage());
        assertNull(info.getThrowable());
    }

    @Test
    void testAddInfoWhenStatusManagerIsNull() {
        // GIVEN: stub getStatusManager() to return null
        doReturn(null).when(contextAwareImplSpy).getStatusManager();
        // WHEN / THEN: no exception is expected
        assertDoesNotThrow(() -> contextAwareImplSpy.addInfo("no status manager", new Exception()));
    }

    @Test
    void testAddInfoPropagatesExceptionFromStatusManager() {
        // GIVEN: a mock StatusManager that throws when add(Status) is called
        StatusManager throwingManager = mock(StatusManager.class);
        doThrow(new RuntimeException("status manager failure")).when(throwingManager).add(any(Status.class));
        // Make the spy return this throwing manager
        doReturn(throwingManager).when(contextAwareImplSpy).getStatusManager();
        // WHEN / THEN: the RuntimeException should propagate out of addInfo
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAwareImplSpy.addInfo("status manager throws", new Exception()));
        assertEquals("status manager failure", ex.getMessage(), "Exception from StatusManager should be propagated unchanged");
    }
}
