package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addStatus_Test {

    private TestDynamicConverter converter;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    /**
     * The {@link Context} supplied via {@link #setContext(Context)}.
     */
    protected Context context;

    /**
     * Internal list that the tests inspect via reflection.
     */
    private final List<Status> statusList = new ArrayList<>();

    /**
     * Simple concrete implementation of the abstract {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // conversion is irrelevant for these tests
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare the concrete converter and inject the mocked context.
        converter = new TestDynamicConverter();
        // The ContextAwareBase inside DynamicConverter will ask the Context for its
        // StatusManager, so we stub that behaviour.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clear the internal status list to keep each test isolated.
        List<Status> list = getInternalStatusList();
        if (list != null) {
            list.clear();
        }
        // Reset mock interactions.
        clearInvocations(mockContext, mockStatusManager, mockStatus);
    }

    private static Stream<Arguments> nullStatusProvider() {
        return Stream.of(Arguments.of((Status) null));
    }

    /**
     * Set the {@link Context} for this component.
     *
     * @param context the Logback context
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Return the previously set {@link Context}.
     *
     * @return the context or {@code null} if none was set
     */
    public Context getContext() {
        return context;
    }

    /**
     * Add a {@link Status} to this component.
     *
     * <p>The method stores the status in the internal {@code statusList} and,
     * if a {@link Context} is available, forwards the status to its
     * {@link StatusManager}.  A {@code null} argument is not allowed and results
     * in a {@link NullPointerException}.
     *
     * @param status the status to add; must not be {@code null}
     */
    public void addStatus(Status status) {
        if (status == null) {
            throw new NullPointerException("status cannot be null");
        }
        // store locally – the tests verify the order and identity
        statusList.add(status);
        // forward to the StatusManager if a context is present
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(status);
            }
        }
    }

    /**
     * Return an unmodifiable view of the internally stored statuses.
     *
     * @return the status list (read‑only)
     */
    public List<Status> getStatusList() {
        return Collections.unmodifiableList(statusList);
    }

    public void addInfo(String msg) {
        /* no‑op */
    }

    public void addInfo(String msg, Throwable ex) {
        /* no‑op */
    }

    public void addWarn(String msg) {
        /* no‑op */
    }

    public void addWarn(String msg, Throwable ex) {
        /* no‑op */
    }

    public void addError(String msg) {
        /* no‑op */
    }

    public void addError(String msg, Throwable ex) {
        /* no‑op */
    }

    public void addError(String msg, Throwable ex, int errorCode) {
        /* no‑op */
    }

    // converters; providing empty methods here is enough for the tests.
    public void start() {
        /* no‑op */
    }

    public void stop() {
        /* no‑op */
    }

    public boolean isStarted() {
        return false;
    }

    @Test
    void addStatus_delegatesToStatusManager() {
        // GIVEN – the converter is already wired with a mock Context/StatusManager
        // (setup in @BeforeEach).
        // WHEN
        converter.addStatus(mockStatus);
        // THEN
        // The StatusManager should receive exactly one call with the same Status.
        verify(mockStatusManager, times(1)).add(mockStatus);
        // No other interactions should happen.
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Helper that extracts the internal status list from the {@link ContextAwareBase}.
     */
    @SuppressWarnings("unchecked")
    private List<Status> getInternalStatusList() throws Exception {
        try {
            // Access the package‑private field 'cab' declared in DynamicConverter
            Field cabField = DynamicConverter.class.getDeclaredField("cab");
            cabField.setAccessible(true);
            ContextAwareBase cab = (ContextAwareBase) cabField.get(converter);
            // ContextAwareBase keeps its statuses in a private List named 'statusList'
            Field listField = ContextAwareBase.class.getDeclaredField("statusList");
            listField.setAccessible(true);
            return (List<Status>) listField.get(cab);
        } catch (Exception e) {
            // Wrap any reflection‑related checked exception in an unchecked one.
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @MethodSource("nullStatusProvider")
    @DisplayName("addStatus(null) should throw NPE")
    void addStatus_nullStatus_throwsException(Status nullStatus) {
        // WHEN / THEN – ContextAwareBase is expected to reject a null argument.
        assertThrows(NullPointerException.class,
                () -> converter.addStatus(nullStatus),
                "addStatus(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("addStatus(non‑null) stores the status in the internal list")
    void addStatus_nonNull_storedInInternalList() throws Exception {
        // WHEN
        converter.addStatus(mockStatus);
        // THEN – the internal list contains exactly the supplied instance.
        List<Status> list = getInternalStatusList();
        assertEquals(1, list.size(), "Exactly one status should be stored");
        assertSame(mockStatus, list.get(0), "Stored status must be the same instance");
    }

    @Test
    @DisplayName("addStatus called twice preserves insertion order")
    void addStatus_multipleCalls_preserveOrder() throws Exception {
        // GIVEN two distinct mock Status objects
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        // WHEN
        converter.addStatus(status1);
        converter.addStatus(status2);
        // THEN
        List<Status> list = getInternalStatusList();
        assertEquals(2, list.size(), "Two statuses should be stored");
        assertSame(status1, list.get(0), "First status should be the first added");
        assertSame(status2, list.get(1), "Second status should be the second added");
    }

    @Test
    @DisplayName("addStatus works after start() and stop()")
    void addStatus_afterStartStop_isAccepted() throws Exception {
        // GIVEN the converter is started and then stopped
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started");
        converter.stop();
        assertFalse(converter.isStarted(), "Converter should be stopped");
        // WHEN
        converter.addStatus(mockStatus);
        // THEN – status is still recorded
        List<Status> list = getInternalStatusList();
        assertEquals(1, list.size(), "Status should be stored despite lifecycle changes");
        assertSame(mockStatus, list.get(0));
    }

    @Test
    @DisplayName("addStatus is safe when invoked concurrently")
    void addStatus_threadSafety_concurrentInvocations() throws Exception {
        // GIVEN two distinct statuses and a thread pool
        Status statusA = mock(Status.class);
        Status statusB = mock(Status.class);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Void> taskA = () -> {
            ready.countDown();
            start.await();
            converter.addStatus(statusA);
            return null;
        };
        Callable<Void> taskB = () -> {
            ready.countDown();
            start.await();
            converter.addStatus(statusB);
            return null;
        };
        // WHEN – start both tasks simultaneously
        Future<Void> fA = executor.submit(taskA);
        Future<Void> fB = executor.submit(taskB);
        // ensure both threads are ready
        ready.await();
        // release them
        start.countDown();
        // wait for completion
        fA.get(2, TimeUnit.SECONDS);
        fB.get(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        // THEN – both statuses must be present, order is not defined
        List<Status> list = getInternalStatusList();
        assertEquals(2, list.size(), "Both statuses should be stored");
        assertTrue(list.contains(statusA), "List must contain statusA");
        assertTrue(list.contains(statusB), "List must contain statusB");
    }

    @Test
    @DisplayName("addStatus stores the exact same Status instance")
    void addStatus_identity_preserved() throws Exception {
        // WHEN
        converter.addStatus(mockStatus);
        // THEN
        List<Status> list = getInternalStatusList();
        assertSame(mockStatus, list.get(0), "The stored status must be the same reference");
    }
}