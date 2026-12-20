import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addWarn_Test {

    /**
     * Mocked {@link StatusManager} that will receive the created status.
     */
    @Mock
//     StatusManager statusManagerMock;

    /**
     * Instance of a concrete {@link ContextAwareBase} used for the tests.
     */
//     ContextAwareBase contextAware;

//     class RecordingStatusManager implements StatusManager {

        final List<Status> recorded = new ArrayList<>();

//         @Override
//         public void add(Status status) {
//             recorded.add(status);
//         }

//         @Override
//         public void add(Status status, int i) {
//             recorded.add(status);
//         }

//         @Override
//         public List<Status> getCopyOfStatusList() {
//             return new ArrayList<>(recorded);
//         }

//         @Override
//         public List<Status> getLevelList() {
//             return null;
//         }

//         @Override
//         public void addInfo(String s) {
//         }

//         @Override
//         public void addInfo(String s, Throwable throwable) {
//         }

//         @Override
//         public void addWarn(String s) {
//         }

//         @Override
//         public void addWarn(String s, Throwable throwable) {
//         }

//         @Override
//         public void addError(String s) {
//         }

//         @Override
//         public void addError(String s, Throwable throwable) {
//         }
    }

    /**
     * Simple {@link StatusManager} implementation that records added statuses.
     */
//     class RecordingStatusManager implements StatusManager {

        final List<Status> recorded = new ArrayList<>();

        @Override
        public void add(Status status) {
            recorded.add(status);
        }

        @Override
        public void add(Status status, int i) {
            recorded.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(recorded);
        }

        @Override
        public List<Status> getLevelList() {
            return null;
        }

        @Override
        public void addInfo(String s) {
        }

        @Override
        public void addInfo(String s, Throwable throwable) {
        }

        @Override
        public void addWarn(String s) {
        }

        @Override
        public void addWarn(String s, Throwable throwable) {
        }

        @Override
        public void addError(String s) {
        }

        @Override
        public void addError(String s, Throwable throwable) {
        }
    }

//     class RecordingStatusManager implements StatusManager {

        final List<Status> recorded = new ArrayList<>();

        @Override
        public void add(Status status) {
            recorded.add(status);
        }

        @Override
        public void add(Status status, int i) {
            recorded.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(recorded);
        }

        @Override
        public List<Status> getLevelList() {
            return null;
        }

        @Override
        public void addInfo(String s) {
        }

        @Override
        public void addInfo(String s, Throwable throwable) {
        }

        @Override
        public void addWarn(String s) {
        }

        @Override
        public void addWarn(String s, Throwable throwable) {
        }

        @Override
        public void addError(String s) {
        }

        @Override
        public void addError(String s, Throwable throwable) {
        }
    }

    /**
     * Simple {@link StatusManager} implementation that records added statuses.
     */
    @BeforeEach
    void setupBeforeEach() {
        /* We create an anonymous subclass of ContextAwareBase that overrides
           {@link ContextAwareBase#getStatusManager()} to return the mocked
           StatusManager. This allows us to capture the status that
           {@code addWarn} ultimately forwards. */
//         contextAware = new ContextAwareBase() {

//             @Override
//             public StatusManager getStatusManager() {
                return statusManagerMock;
            }
        };
        // Use a spy so that we can verify interactions with the concrete methods
        // (e.g., addStatus) if needed.
        contextAware = spy(contextAware);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions between tests.
        reset(statusManagerMock);
    }

    private static Stream<Arguments> nullMessageProvider() {
        return Stream.of(Arguments.of(((String) (null))));
    }

    @Test
    void addWarn_shouldCreateWarnStatusWithMessageAndOrigin_andPassItToStatusManager() {
        // GIVEN
        String warningMessage = "test warning";
        // WHEN
        contextAware.addWarn(warningMessage);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertNotNull(capturedStatus, "A status should have been added to the manager");
        assertTrue(capturedStatus instanceof WarnStatus, "The added status must be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) capturedStatus;
        assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the message supplied to addWarn");
        assertEquals(contextAware.getDeclaredOrigin(), warnStatus.getOrigin(), "WarnStatus origin must be the declared origin of the ContextAwareBase instance");
    }

    @Test
    void addWarn_standardMessage_isWrappedAndForwarded() {
        // GIVEN
        String msg = "Standard warning message";
        // WHEN
        contextAware.addWarn(msg);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertNotNull(status, "Status must not be null");
        assertTrue(status instanceof WarnStatus, "Status should be a WarnStatus");
        WarnStatus warn = (WarnStatus) status;
        assertEquals(msg, warn.getMessage(), "Message must be preserved");
        assertEquals(contextAware.getDeclaredOrigin(), warn.getOrigin(), "Origin must be the declared origin");
    }

    @Test
    void addWarn_emptyMessage_isAccepted() {
        contextAware.addWarn("");
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals("", ws.getMessage(), "Empty string should be kept as‑is");
    }

    @Test
    void addWarn_nullMessage_isStoredAsNull() {
        contextAware.addWarn(null);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertNull(ws.getMessage(), "Message should be null");
    }

//     @Test
//     void addWarn_nullOrigin_isHandled() {
//         // Subclass that forces getDeclaredOrigin() to return null
//         ContextAwareBase withNullOrigin = new ContextAwareBase() {
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 return statusManagerMock;
//             }
// 
//             @Override
//             protected Object getDeclaredOrigin() {
//                 return null;
//             }
//         };
//         withNullOrigin = spy(withNullOrigin);
//         withNullOrigin.addWarn("Warning with null origin");
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(statusManagerMock).add(captor.capture());
//         WarnStatus ws = (WarnStatus) captor.getValue();
//         assertNull(ws.getOrigin(), "Origin should be null");
//     }

//     @Test
//     void addWarn_withoutStatusManager_throwsNullPointerException() {
//         // Instance that does NOT override getStatusManager() – default returns null
//         ContextAwareBase noManager = new ContextAwareBase() {
//         };
//         assertThrows(NullPointerException.class, () -> noManager.addWarn("Warning with no StatusManager"), "Calling addWarn with a null StatusManager should NPE");
//     }

//     @Test
//     void addWarn_customStatusManager_recordsExactlyOneWarnStatus() {
//         // Custom manager that records added statuses
//         class RecordingStatusManager implements StatusManager {
// 
//             final List<Status> recorded = new ArrayList<>();
// 
//             @Override
//             public void add(Status status) {
//                 recorded.add(status);
//             }
// 
//             @Override
//             public void add(Status status, int i) {
//                 recorded.add(status);
//             }
// 
//             @Override
//             public List<Status> getCopyOfStatusList() {
//                 return new ArrayList<>(recorded);
//             }
// 
//             @Override
//             public List<Status> getLevelList() {
//                 return null;
//             }
// 
//             @Override
//             public void addInfo(String s) {
//             }
// 
//             @Override
//             public void addInfo(String s, Throwable throwable) {
//             }
// 
//             @Override
//             public void addWarn(String s) {
//             }
// 
//             @Override
//             public void addWarn(String s, Throwable throwable) {
//             }
// 
//             @Override
//             public void addError(String s) {
//             }
// 
//             @Override
//             public void addError(String s, Throwable throwable) {
//             }
//         }
//         RecordingStatusManager recMgr = new RecordingStatusManager();
//         ContextAwareBase withCustomMgr = new ContextAwareBase() {
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 return recMgr;
//             }
//         };
//         withCustomMgr.addWarn("Warning with custom StatusManager");
//         assertEquals(1, recMgr.recorded.size(), "Exactly one status should be recorded");
//         assertTrue(recMgr.recorded.get(0) instanceof WarnStatus, "Recorded status must be a WarnStatus");
//         WarnStatus ws = (WarnStatus) recMgr.recorded.get(0);
//         assertEquals("Warning with custom StatusManager", ws.getMessage(), "Message must match");
//         assertEquals(withCustomMgr.getDeclaredOrigin(), ws.getOrigin(), "Origin must be the declared origin");
//     }

    @ParameterizedTest
    @ValueSource(strings = { "   leading and trailing spaces   " })
    void addWarn_preservesWhitespace(String msg) {
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        assertEquals(msg, ((WarnStatus) captor.getValue()).getMessage(), "Whitespace should be preserved");
    }

    @Test
    void addWarn_preservesNewlineCharacter() {
        String msg = "Warning with\nnewline characters";
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        assertEquals(msg, ((WarnStatus) captor.getValue()).getMessage(), "Newline characters must be preserved");
    }

    @Test
    void addWarn_handlesUnicodeCharacters() {
        String msg = "⚠️ Unicode warning 🚀";
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        assertEquals(msg, ((WarnStatus) captor.getValue()).getMessage(), "Unicode symbols must be retained");
    }

    @Test
    void addWarn_longMessage_isNotTruncated() {
        StringBuilder sb = new StringBuilder();
        sb.append("a".repeat(10_000));
        String longMsg = sb.toString();
        contextAware.addWarn(longMsg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        assertEquals(10_000, ((WarnStatus) captor.getValue()).getMessage().length(), "Message length should be exactly 10,000 characters");
    }

    @Test
    void addWarn_placeholderIsNotFormatted() {
        String msg = "Warning with %s placeholder";
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        assertEquals(msg, ((WarnStatus) captor.getValue()).getMessage(), "Placeholders must remain literal");
    }

    @Test
    void addWarn_statusManagerThrowsRuntimeException_propagates() {
        doThrow(new RuntimeException("boom")).when(statusManagerMock).add(any());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAware.addWarn("Message causing manager exception"));
        assertEquals("boom", ex.getMessage(), "Exception message must be propagated");
    }

    @Test
    void addWarn_multipleCalls_incrementCount() {
        contextAware.addWarn("first");
        contextAware.addWarn("second");
        contextAware.addWarn("third");
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock, times(3)).add(captor.capture());
        List<Status> captured = captor.getAllValues();
        assertEquals(3, captured.size(), "Three statuses should have been added");
        for (int i = 0; i < captured.size(); i++) {
            WarnStatus ws = (WarnStatus) captured.get(i);
            assertEquals(ws.getMessage(), i == 0 ? "first" : i == 1 ? "second" : "third", "Each call must forward its own message");
        }
    }

    @Test
    void addWarn_withContextSet_doesNotAffectStatus() {
        Context dummyContext = mock(Context.class);
        contextAware.setContext(dummyContext);
        assertNotNull(contextAware.getContext(), "Context should be set");
        String msg = "Warning when context is set";
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertEquals(msg, ws.getMessage(), "Message must be unchanged");
        assertEquals(contextAware.getDeclaredOrigin(), ws.getOrigin(), "Origin must still be the declared origin");
    }

//     @Test
//     void addWarn_getDeclaredOriginThrows_propagatesException() {
//         ContextAwareBase brokenOrigin = new ContextAwareBase() {
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 return statusManagerMock;
//             }
// 
//             @Override
//             protected Object getDeclaredOrigin() {
//                 throw new IllegalStateException("origin broken");
//             }
//         };
//         brokenOrigin = spy(brokenOrigin);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> brokenOrigin.addWarn("any warning message"));
//         assertEquals("origin broken", ex.getMessage(), "Exception from getDeclaredOrigin must propagate");
//     }

//     @Test
//     void addWarn_overriddenAddStatusThrows_propagatesException() {
//         ContextAwareBase brokenAddStatus = new ContextAwareBase() {
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 return statusManagerMock;
//             }
// 
//             @Override
//             public void addStatus(Status status) {
//                 throw new IllegalStateException("addStatus broken");
//             }
//         };
//         brokenAddStatus = spy(brokenAddStatus);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> brokenAddStatus.addWarn("warning triggering addStatus exception"));
//         assertEquals("addStatus broken", ex.getMessage(), "Exception from overridden addStatus must propagate");
//     }

    @ParameterizedTest
    @MethodSource("nullMessageProvider")
    void addWarn_nullMessage_isHandledWithoutException(String msg) {
        // This test simply ensures no exception is thrown and a WarnStatus is added.
        contextAware.addWarn(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(statusManagerMock).add(captor.capture());
        WarnStatus ws = (WarnStatus) captor.getValue();
        assertNull(ws.getMessage(), "Message should be null when null is supplied");
    }
}