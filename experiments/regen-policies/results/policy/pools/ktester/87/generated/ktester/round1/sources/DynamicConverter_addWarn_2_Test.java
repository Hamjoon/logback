package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // injected mock for the internal ContextAwareBase
    mockCab;

    /**
     * Concrete implementation of the abstract {@link DynamicConverter} for testing purposes.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for these tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete converter and replace its internal ContextAwareBase with a mock.
        converter = new TestDynamicConverter();
        // The field `cab` has package‑private visibility, so we can assign the mock directly.
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        converter = null;
        mockCab = null;
    }

    /* --------------------------------------------------------------------- */
    private void useRealCab() {
        // replace the mock with a real instance that we can inspect later
        converter.cab = new ContextAwareBase(converter);
    }

    private static Stream<Arguments> provideDelegationCases() {
        return Stream.of(Arguments.of("Test warning message", new Exception("test exception"), "non‑null message & non‑null throwable"), Arguments.of("Only message, no throwable", null, "non‑null message & null throwable"), Arguments.of(null, new IllegalStateException("illegal state"), "null message & non‑null throwable"), Arguments.of(null, null, "null message & null throwable"));
    }

    private static Stream<Arguments> provideEmptyAndWhitespaceCases() {
        return Stream.of(Arguments.of("", null, "empty string message"), Arguments.of("   ", null, "whitespace‑only message"));
    }

    @Test
    void addWarn_delegatesToContextAwareBase() {
        // given
        String warningMessage = "test warning";
        Throwable cause = new IllegalStateException("cause");
        // when
        converter.addWarn(warningMessage, cause);
        // then
        verify(mockCab, times(1)).addWarn(warningMessage, cause);
        verifyNoMoreInteractions(mockCab);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("provideDelegationCases")
    void addWarn_createsCorrectStatus(String msg, Throwable ex, String description) {
        useRealCab();
        // when
        converter.addWarn(msg, ex);
        // then
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one Status should have been added – " + description);
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN – " + description);
        assertEquals(msg, status.getMessage(), "Message stored in Status does not match – " + description);
        assertSame(ex, status.getThrowable(), "Throwable stored in Status does not match – " + description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("provideEmptyAndWhitespaceCases")
    void addWarn_handlesEmptyOrWhitespaceMessage(String msg, Throwable ex, String expectedDesc) {
        useRealCab();
        converter.addWarn(msg, ex);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one Status expected – " + expectedDesc);
        Status s = statusList.get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_handlesVeryLongMessage() {
        useRealCab();
        // 5000 'a' characters
        String longMessage = "a".repeat(5000);
        converter.addWarn(longMessage, null);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one Status expected for long message");
        Status s = statusList.get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals(5000, s.getMessage().length(), "Message length must be 5000");
        assertEquals(longMessage, s.getMessage());
        assertNull(s.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_preservesThrowableCause() {
        useRealCab();
        IllegalArgumentException iae = new IllegalArgumentException("outer", new NullPointerException("root cause"));
        converter.addWarn("warning with cause", iae);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size());
        Status s = statusList.get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals("warning with cause", s.getMessage());
        Throwable stored = s.getThrowable();
        assertSame(iae, stored);
        assertTrue(stored instanceof IllegalArgumentException);
        assertNotNull(stored.getCause());
        assertTrue(stored.getCause() instanceof NullPointerException);
        assertEquals("root cause", stored.getCause().getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_handlesCheckedException() {
        useRealCab();
        java.io.IOException ioEx = new java.io.IOException("disk error");
        converter.addWarn("IO warning", ioEx);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size());
        Status s = statusList.get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals("IO warning", s.getMessage());
        assertSame(ioEx, s.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_multipleInvocations_preserveOrder() {
        useRealCab();
        Exception firstEx = new Exception("first ex");
        converter.addWarn("first warning", firstEx);
        converter.addWarn("second warning", null);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Two statuses should be present");
        Status first = statusList.get(0);
        assertEquals(Status.WARN, first.getLevel());
        assertEquals("first warning", first.getMessage());
        assertSame(firstEx, first.getThrowable());
        Status second = statusList.get(1);
        assertEquals(Status.WARN, second.getLevel());
        assertEquals("second warning", second.getMessage());
        assertNull(second.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_afterStop_isStillRecorded() {
        useRealCab();
        // simulate lifecycle stop
        converter.stop();
        RuntimeException runtimeEx = new RuntimeException("after stop");
        converter.addWarn("warning after stop", runtimeEx);
        List<Status> statusList = converter.cab.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Status must be recorded even after stop()");
        Status s = statusList.get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals("warning after stop", s.getMessage());
        assertSame(runtimeEx, s.getThrowable());
    }
}
