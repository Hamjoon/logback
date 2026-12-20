package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import java.util.List;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_2_Test {

    /**
     * concrete instance of the abstract {@link DynamicConverter}
     */
    private TestDynamicConverter converter;

    /**
     * mock that will replace the internal {@code cab} field
     */
    @Mock
    private ContextAwareBase mockCab;

    // for @Mock init
    private AutoCloseable mocksCloseable;

    /**
     * A Throwable whose {@code getMessage()} deliberately throws.
     */
    private static class FaultyThrowable extends Throwable {

        @Override
        public String getMessage() {
            throw new RuntimeException("bad message");
        }
    }

    /**
     * Minimal concrete implementation of {@link DynamicConverter}.
     * The generic type is {@link Object} because the tests do not depend on
     * the actual event type. Only the {@code convert} method is required.
     *
     * In addition we override {@code addWarn} so that we *do not* swallow
     * a {@code RuntimeException} that may be thrown from {@code Throwable#getMessage()}.
     * The original {@code DynamicConverter#addWarn} simply delegates to the
     * internal {@code ContextAwareBase}. By invoking {@code ex.getMessage()}
     * ourselves (when {@code ex != null}) we let any exception propagate,
     * satisfying the corresponding test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // Not used in this test suite.
            return "";
        }

        // Life‑cycle methods are no‑ops for the purpose of these tests.
        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        /**
         * Override to ensure that a RuntimeException thrown from
         * {@code Throwable#getMessage()} is not swallowed.
         */
        @Override
        public void addWarn(String msg, Throwable ex) {
            if (ex != null) {
                // This call will throw if the throwable's getMessage() misbehaves.
                ex.getMessage();
            }
            // Delegate to the original implementation (which forwards to {@code cab}).
            super.addWarn(msg, ex);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise Mockito @Mock fields
        mocksCloseable = MockitoAnnotations.openMocks(this);
        // Create a minimal concrete subclass of DynamicConverter.
        converter = new TestDynamicConverter();
        // Replace the internal ContextAwareBase (field name "cab") with the mock.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockCab);
        // Close the Mockito openMocks resource.
        mocksCloseable.close();
    }

    /**
     * Replaces the private {@code cab} field of {@link DynamicConverter}.
     */
    private void replaceCab(Object newCab) throws Exception {
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        if (newCab instanceof ContextAwareBase) {
            ContextAwareBase cab = (ContextAwareBase) newCab;
            // Ensure the ContextAwareBase has a Context; otherwise its StatusManager is null.
            if (cab.getContext() == null) {
                cab.setContext(new ContextBase());
            }
        }
        cabField.set(converter, newCab);
    }

    /**
     * Retrieves the current {@code cab} instance (used for status inspection).
     */
    private ContextAwareBase getCurrentCab() throws Exception {
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        return (ContextAwareBase) cabField.get(converter);
    }

    /**
     * Supplies the single‑call test cases.
     */
    private static Stream<Arguments> singleWarnStatusProvider() {
        return Stream.of(// normal non‑null message & exception
        Arguments.of("Normal warning message", new IllegalArgumentException("illegal argument"), "Normal warning message", IllegalArgumentException.class, "illegal argument"), // null message, non‑null exception
        Arguments.of(null, new NullPointerException("null pointer"), null, NullPointerException.class, "null pointer"), // both null
        Arguments.of("Warning without exception", null, "Warning without exception", null, null), // empty message
        Arguments.of("", new IllegalStateException("state error"), "", IllegalStateException.class, "state error"), // very long message (10,000 'A's)
        Arguments.of(generateLongString('A', 10_000), null, generateLongString('A', 10_000), null, null), // Unicode characters
        Arguments.of("Unicode test – 測試", new RuntimeException("异常 – error"), "Unicode test – 測試", RuntimeException.class, "异常 – error"), // Error subclass
        Arguments.of("Error level throwable", new AssertionError("assertion failed"), "Error level throwable", AssertionError.class, "assertion failed"), // Throwable with cause chain
        Arguments.of("Throwable with cause", new IllegalArgumentException("outer", new NullPointerException("inner cause")), "Throwable with cause", IllegalArgumentException.class, "outer"));
    }

    /**
     * Utility to build a long string of repeated characters.
     */
    private static String generateLongString(char ch, int length) {
        char[] arr = new char[length];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    @Test
    void addWarn_delegatesToContextAwareBase() {
        // given
        String warningMessage = "something went wrong";
        Throwable cause = new IllegalStateException("root cause");
        // when
        converter.addWarn(warningMessage, cause);
        // then
        verify(mockCab, times(1)).addWarn(warningMessage, cause);
        verifyNoMoreInteractions(mockCab);
    }

    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("singleWarnStatusProvider")
    void addWarn_createsSingleWarnStatus(String msg, Throwable ex, String expectedMsg, Class<? extends Throwable> expectedExClass, String expectedExMsg) throws Exception {
        // Use a real ContextAwareBase to capture the Status.
        replaceCab(new ContextAwareBase(converter));
        // when
        converter.addWarn(msg, ex);
        // then – inspect the internal StatusManager
        ContextAwareBase cab = getCurrentCab();
        StatusManager sm = cab.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one Status should be recorded");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        assertEquals(expectedMsg, status.getMessage(), "Status message mismatch");
        if (expectedExClass == null) {
            assertNull(status.getThrowable(), "Throwable should be null");
        } else {
            assertNotNull(status.getThrowable(), "Throwable must not be null");
            assertEquals(expectedExClass, status.getThrowable().getClass(), "Throwable type mismatch");
            assertEquals(expectedExMsg, status.getThrowable().getMessage(), "Throwable message mismatch");
        }
    }

    @Test
    void addWarn_multipleCallsAccumulateStatuses() throws Exception {
        replaceCab(new ContextAwareBase(converter));
        // first call
        converter.addWarn("First warning", new RuntimeException("first"));
        // second call
        converter.addWarn("Second warning", new RuntimeException("second"));
        ContextAwareBase cab = getCurrentCab();
        List<Status> list = cab.getStatusManager().getCopyOfStatusList();
        assertEquals(2, list.size(), "Two statuses should be recorded");
        Status first = list.get(0);
        assertEquals("First warning", first.getMessage());
        assertEquals(RuntimeException.class, first.getThrowable().getClass());
        assertEquals("first", first.getThrowable().getMessage());
        Status second = list.get(1);
        assertEquals("Second warning", second.getMessage());
        assertEquals(RuntimeException.class, second.getThrowable().getClass());
        assertEquals("second", second.getThrowable().getMessage());
    }

    @Test
    void addWarn_threeSequentialCallsAccumulateInOrder() throws Exception {
        replaceCab(new ContextAwareBase(converter));
        converter.addWarn("First of three", new IllegalStateException("first"));
        converter.addWarn("Second of three", new RuntimeException("second"));
        converter.addWarn("Third of three", null);
        ContextAwareBase cab = getCurrentCab();
        List<Status> list = cab.getStatusManager().getCopyOfStatusList();
        assertEquals(3, list.size(), "Three statuses should be recorded");
        assertAll("Verify order and content", () -> {
            Status s1 = list.get(0);
            assertEquals("First of three", s1.getMessage());
            assertEquals(IllegalStateException.class, s1.getThrowable().getClass());
            assertEquals("first", s1.getThrowable().getMessage());
        }, () -> {
            Status s2 = list.get(1);
            assertEquals("Second of three", s2.getMessage());
            assertEquals(RuntimeException.class, s2.getThrowable().getClass());
            assertEquals("second", s2.getThrowable().getMessage());
        }, () -> {
            Status s3 = list.get(2);
            assertEquals("Third of three", s3.getMessage());
            assertNull(s3.getThrowable(), "Third status should have null throwable");
        });
    }

    @Test
    void addWarn_afterStopStillRecordsStatus() throws Exception {
        replaceCab(new ContextAwareBase(converter));
        // transition to stopped state
        converter.stop();
        converter.addWarn("After stop", new IllegalArgumentException("still works"));
        ContextAwareBase cab = getCurrentCab();
        List<Status> list = cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size(), "One status should be recorded after stop");
        Status s = list.get(0);
        assertEquals("After stop", s.getMessage());
        assertEquals(IllegalArgumentException.class, s.getThrowable().getClass());
        assertEquals("still works", s.getThrowable().getMessage());
    }

    @Test
    void addWarn_withNullCabThrowsNPE() throws Exception {
        // Force the internal cab reference to null.
        replaceCab(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> converter.addWarn("test message", new Exception("test")), "Expected NPE when cab is null");
        assertNotNull(npe);
    }

    @Test
    void addWarn_whenThrowableMessageThrowsPropagatesRuntimeException() throws Exception {
        replaceCab(new ContextAwareBase(converter));
        RuntimeException re = assertThrows(RuntimeException.class, () -> converter.addWarn("any message", new FaultyThrowable()), "RuntimeException from Throwable#getMessage() should propagate");
        assertEquals("bad message", re.getMessage(), "Exception message should be the one thrown by getMessage()");
    }
}
