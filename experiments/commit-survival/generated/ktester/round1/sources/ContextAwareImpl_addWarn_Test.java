package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addWarn_Test {

    /**
     * Mocked {@link Context} that would be supplied to the SUT.
     */
    @Mock
    Context mockContext;

    /**
     * The object used as the origin for status messages.
     */
    private Object origin;

    /**
     * The spy‑wrapped instance of {@link ContextAwareImpl} under test.
     */
    private ContextAwareImpl spyContextAware;

    /**
     * Mocked {@link StatusManager} used for the integration test.
     */
    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mock annotations (handled automatically by MockitoExtension
        // but kept for clarity when additional manual mocks are added later).
        MockitoAnnotations.openMocks(this);
        // Simple, deterministic origin object.
        origin = new Object();
        // Create a real instance and then spy on it so we can verify the
        // protected call to addStatus without touching private fields.
        ContextAwareImpl realInstance = new ContextAwareImpl(mockContext, origin);
        spyContextAware = spy(realInstance);
    }

    /**
     * Helper that creates a fresh instance (and spy) for each test case.
     */
    private void initSut(Object originObject) {
        this.origin = originObject;
        // The real constructor of ContextAwareImpl that accepts (Context, Object) exists in the library.
        ContextAwareImpl realInstance = new ContextAwareImpl(mockContext, originObject);
        this.spyContextAware = spy(realInstance);
    }

    /**
     * Provides a stream of arguments for the basic behaviour tests.
     * Each argument consists of:
     *   - the warning message (may be null or empty)
     *   - the origin object (may be null)
     */
    private static Stream<Arguments> basicWarnMessages() {
        return Stream.of(// standard message, non‑null origin
        Arguments.of("Standard warning message", new Object()), // null message, non‑null origin
        Arguments.of(null, new Object()), // empty string, non‑null origin
        Arguments.of("", new Object()), // special characters
        Arguments.of("Warning with special chars !@#$$%^&*()", new Object()), // long concatenated message (1000 'a')
        Arguments.of("Long warning message " + "a".repeat(1000), new Object()), // origin explicitly null
        Arguments.of("Origin is null test", null));
    }

    @Test
    void addWarn_ShouldCreateWarnStatusAndDelegateToAddStatus() {
        // GIVEN
        final String warningMessage = "Something went wrong";
        // WHEN
        spyContextAware.addWarn(warningMessage);
        // THEN
        // Capture the argument passed to addStatus and assert its properties.
        verify(spyContextAware, times(1)).addStatus(argThat(status -> status instanceof WarnStatus && ((WarnStatus) status).getMessage().equals(warningMessage) && ((WarnStatus) status).getOrigin() == origin));
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}'', originIsNull={2}")
    @MethodSource("basicWarnMessages")
    void addWarn_BasicBehaviour(String msg, Object originObject) {
        // GIVEN
        initSut(originObject);
        // WHEN
        spyContextAware.addWarn(msg);
        // THEN – capture the argument passed to addStatus and verify its fields
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware, times(1)).addStatus(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status should be a WarnStatus");
        WarnStatus ws = (WarnStatus) captured;
        assertEquals(msg, ws.getMessage(), "WarnStatus message should match the supplied message");
        assertSame(originObject, ws.getOrigin(), "WarnStatus origin should be the object supplied to the constructor");
    }

    @Test
    void addWarn_WhitespaceMessage() {
        initSut(new Object());
        // three spaces
        String msg = "   ";
        spyContextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware).addStatus(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(msg, ws.getMessage());
        assertSame(origin, ws.getOrigin());
    }

    @Test
    void addWarn_ControlCharactersMessage() {
        initSut(new Object());
        // newline + tab
        String msg = "\n\t";
        spyContextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware).addStatus(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(msg, ws.getMessage());
        assertSame(origin, ws.getOrigin());
    }

    @Test
    void addWarn_UnicodeAndEmojiMessage() {
        initSut(new Object());
        String msg = "警告 🚨";
        spyContextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware).addStatus(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(msg, ws.getMessage());
        assertSame(origin, ws.getOrigin());
    }

    @Test
    void addWarn_VeryLargeMessage() {
        initSut(new Object());
        String msg = "x".repeat(10_000);
        spyContextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware).addStatus(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(10_000, ws.getMessage().length());
        assertEquals(msg, ws.getMessage());
        assertSame(origin, ws.getOrigin());
    }

    @Test
    void addWarn_CustomOriginObject() {
        Integer customOrigin = Integer.valueOf(42);
        initSut(customOrigin);
        String msg = "Custom origin test";
        spyContextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyContextAware).addStatus(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(msg, ws.getMessage());
        assertSame(customOrigin, ws.getOrigin(), "Origin should be the exact object passed to the constructor");
    }

    @Test
    void addWarn_DelegatesToStatusManager() {
        // GIVEN – context returns a mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        initSut(new Object());
        String msg = "Integration test message";
        // WHEN
        spyContextAware.addWarn(msg);
        // THEN – the manager should receive exactly one WarnStatus with correct data
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof WarnStatus, "StatusManager should receive a WarnStatus");
        WarnStatus ws = (WarnStatus) status;
        assertEquals(msg, ws.getMessage());
        assertSame(origin, ws.getOrigin());
    }

    @Test
    void addWarn_NoStatusManager_throwsNullPointerException() {
        // GIVEN – context returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        initSut(new Object());
        // WHEN / THEN – invoking addWarn should propagate NPE from addStatus
        assertThrows(NullPointerException.class, () -> spyContextAware.addWarn("any warning message"));
    }
}
