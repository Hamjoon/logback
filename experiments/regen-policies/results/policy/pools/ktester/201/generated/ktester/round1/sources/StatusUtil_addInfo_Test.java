package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addInfo_Test {

    // -------------------------------------------------------------------------
    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    @Mock
    Context // used only for the Context‑based ctor test
    mockContext;

    // object under test
    StatusUtil statusUtil;

    /**
     * Simple custom caller used in one of the scenarios.
     */
    static class DummyCaller {

        private final String id;

        DummyCaller(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "DummyCaller{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The primary constructor of StatusUtil receives a StatusManager.
        // We inject the mock here.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference.
        reset(mockStatusManager);
    }

    @Test
    void addInfoShouldCreateInfoStatusAndDelegateToStatusManager() {
        // given
        Object caller = this;
        String message = "sample info message";
        // when
        statusUtil.addInfo(caller, message);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "Captured status should be an InfoStatus");
        InfoStatus infoStatus = (InfoStatus) captured;
        assertEquals(message, infoStatus.getMessage(), "Message should be forwarded unchanged");
        assertEquals(caller, infoStatus.getOrigin(), "Caller should be set as origin");
    }

    @Test
    void addInfoMultipleCallsShouldAddCorrespondingInfoStatusInstances() {
        // given
        Object caller1 = "caller1";
        Object caller2 = new Object();
        String msg1 = "first";
        String msg2 = "second";
        // when
        statusUtil.addInfo(caller1, msg1);
        statusUtil.addInfo(caller2, msg2);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(2)).add(captor.capture());
        // verify ordering and content
        InfoStatus first = (InfoStatus) captor.getAllValues().get(0);
        InfoStatus second = (InfoStatus) captor.getAllValues().get(1);
        assertEquals(msg1, first.getMessage());
        assertEquals(caller1, first.getOrigin());
        assertEquals(msg2, second.getMessage());
        assertEquals(caller2, second.getOrigin());
    }

    @Test
    void constructorWithContextShouldObtainStatusManagerFromContext() {
        // given
        // mockContext already created by @Mock; configure its behaviour
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // when
        StatusUtil utilUsingContext = new StatusUtil(mockContext);
        // then
        // The util should use the same mockStatusManager instance internally.
        // We verify this indirectly by calling addInfo and checking the mock interaction.
        Object caller = this;
        String msg = "msg via context ctor";
        utilUsingContext.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage());
        assertEquals(caller, info.getOrigin());
    }

    @Test
    @DisplayName("addInfo - normal behaviour with non‑null caller and message")
    void addInfoNormalBehaviour() {
        Object caller = new Object();
        String msg = "All systems go";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - null caller")
    void addInfoNullCaller() {
        String msg = "Message without caller";
        statusUtil.addInfo(null, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertNull(status.getOrigin(), "Origin should be null when caller is null");
    }

    @Test
    @DisplayName("addInfo - null message")
    void addInfoNullMessage() {
        Object caller = new Object();
        statusUtil.addInfo(caller, null);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertNull(status.getMessage(), "Message should be null when supplied null");
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - both parameters null")
    void addInfoBothNull() {
        statusUtil.addInfo(null, null);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertNull(status.getMessage());
        assertNull(status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - exception propagation from underlying StatusManager")
    void addInfoExceptionPropagation() {
        Object caller = new Object();
        String msg = "trigger exception";
        // Simulate add(Status) throwing a RuntimeException
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(any(Status.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> statusUtil.addInfo(caller, msg), "RuntimeException should propagate unchanged");
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    @DisplayName("addInfo - empty message string")
    void addInfoEmptyMessage() {
        Object caller = new Object();
        String msg = "";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals("", status.getMessage());
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - whitespace‑only message")
    void addInfoWhitespaceMessage() {
        Object caller = new Object();
        String msg = "   \t\n  ";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - very long message")
    void addInfoVeryLongMessage() {
        Object caller = new Object();
        // 10,000 'a' characters
        String msg = "a".repeat(10_000);
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(10_000, status.getMessage().length());
        assertTrue(status.getMessage().chars().allMatch(ch -> ch == 'a'));
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - caller is a custom object")
    void addInfoCustomCaller() {
        DummyCaller caller = new DummyCaller("id-42");
        String msg = "Custom caller test";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(caller, status.getOrigin());
        assertEquals(msg, status.getMessage());
    }

    @Test
    @DisplayName("addInfo - message contains newline and carriage‑return characters")
    void addInfoMessageWithControlChars() {
        Object caller = new Object();
        String msg = "Line1\nLine2\r\nLine3";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - message contains Unicode characters")
    void addInfoUnicodeMessage() {
        Object caller = new Object();
        String msg = "こんにちは世界 🌍";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertEquals(caller, status.getOrigin());
    }

    @Test
    @DisplayName("addInfo - verify InfoStatus level")
    void addInfoLevelCheck() {
        Object caller = new Object();
        String msg = "Level check";
        statusUtil.addInfo(caller, msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        InfoStatus status = (InfoStatus) captor.getValue();
        // InfoStatus extends Status; its level should be Status.INFO (value 0)
        assertEquals(Status.INFO, status.getLevel(), "InfoStatus should carry the INFO level");
    }

    @Test
    @DisplayName("addInfo - addStatus throws a checked exception wrapped in RuntimeException")
    void addInfoCheckedExceptionWrapped() {
        Object caller = new Object();
        String msg = "checked exception";
        // Simulate the underlying StatusManager throwing a checked exception wrapped.
        doThrow(new RuntimeException(new IOException("IO failure"))).when(mockStatusManager).add(any(Status.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> statusUtil.addInfo(caller, msg));
        assertTrue(thrown.getCause() instanceof IOException);
        assertEquals("IO failure", thrown.getCause().getMessage());
    }

    @Test
    @DisplayName("addInfo - null internal StatusManager leads to NPE")
    void addInfoNullStatusManager() throws Exception {
        // Create a StatusUtil with a null StatusManager (allowed by the constructor)
        StatusUtil util = new StatusUtil((StatusManager) null);
        // Force the private field 'sm' to null (in case the ctor sets it)
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(util, null);
        Object caller = new Object();
        String msg = "Test message";
        // Expect a NullPointerException when addInfo tries to delegate to sm.add(...)
        assertThrows(NullPointerException.class, () -> util.addInfo(caller, msg), "Calling addInfo with a null internal StatusManager should throw NPE");
    }
}
