import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
// import ch.qos.logback.core.spi.StatusListener;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addInfo_Test {

//     class DynamicContext implements Context {

//         private final List<RecordingStatusManager> managers = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            RecordingStatusManager m = new RecordingStatusManager();
            managers.add(m);
            return m;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
        }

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
//         public void addStatusListener(StatusListener listener) {
//         }

//         @Override
//         public void removeStatusListener(StatusListener listener) {
//         }

//         @Override
//         public List<StatusListener> getStatusListenerList() {
//             return null;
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
//         public void addStatus(Status status) {
//         }

//         @Override
//         public List<Status> getStatusList() {
//             return null;
//         }
    }

    /**
     * Simple {@link Context} implementation that creates a fresh {@link RecordingStatusManager}
     * for each call to {@code getStatusManager()}.
     */
//     class DynamicContext implements Context {

        private final List<RecordingStatusManager> managers = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            RecordingStatusManager m = new RecordingStatusManager();
            managers.add(m);
            return m;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void addStatusListener(StatusListener listener) {
        }

        @Override
        public void removeStatusListener(StatusListener listener) {
        }

        @Override
        public List<StatusListener> getStatusListenerList() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public List<Status> getStatusList() {
            return null;
        }
    }

    /**
     * Simple {@link StatusManager} implementation that records added statuses.
     */
//     private static class RecordingStatusManager implements StatusManager {

        private final List<Status> recorded = new ArrayList<>();

        @Override
        public void add(Status status) {
            recorded.add(status);
        }

        public List<Status> getRecorded() {
            return recorded;
        }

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

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(recorded);
        }
    }

//     class DynamicContext implements Context {

        private final List<RecordingStatusManager> managers = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            RecordingStatusManager m = new RecordingStatusManager();
            managers.add(m);
            return m;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void addStatusListener(StatusListener listener) {
        }

        @Override
        public void removeStatusListener(StatusListener listener) {
        }

        @Override
        public List<StatusListener> getStatusListenerList() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public List<Status> getStatusList() {
            return null;
        }
    }

    private static Stream<Arguments> normalAndEdgeCases() {
        return Stream.of(Arguments.of(mockContextWithRecordingManager(), "Configuration loaded successfully", "Configuration loaded successfully", false), Arguments.of(mockContextWithRecordingManager(), null, null, false), Arguments.of(mockContextWithRecordingManager(), "", "", false));
    }

    private static Context mockContextWithRecordingManager() {
        RecordingStatusManager manager = new RecordingStatusManager();
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(manager);
        return ctx;
    }

//     @Test
//     void addInfo_shouldCreateInfoStatusAndDelegateToAddStatus() {
//         Context context = mock(Context.class);
//         String message = "sample info message";
//         try (MockedStatic<ConfigurationWatchListUtil> staticMock = mockStatic(ConfigurationWatchListUtil.class)) {
//             staticMock.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> null);
//             ConfigurationWatchListUtil.addInfo(context, message);
//             // verify that the static helper was invoked with the expected arguments
//             staticMock.verify(() -> ConfigurationWatchListUtil.addStatus(eq(context), any(Status.class)));
//         }
//     }

//     @ParameterizedTest(name = "[{index}] message=''{1}''")
//     @MethodSource("normalAndEdgeCases")
//     void addInfo_createsInfoStatus_andAddsToStatusManager(Context context, String inputMsg, String expectedMsg, boolean expectException) {
//         if (expectException) {
//             assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addInfo(context, inputMsg));
//             return;
//         }
//         ConfigurationWatchListUtil.addInfo(context, inputMsg);
//         RecordingStatusManager manager = (RecordingStatusManager) context.getStatusManager();
//         List<Status> recorded = manager.getRecorded();
//         assertEquals(1, recorded.size(), "Exactly one status should be recorded");
//         Status status = recorded.get(0);
//         assertTrue(status instanceof InfoStatus, "Recorded status must be an InfoStatus");
//         InfoStatus infoStatus = ((InfoStatus) status);
//         assertEquals(expectedMsg, infoStatus.getMessage(), "Message stored in InfoStatus does not match");
//         assertSame(ConfigurationWatchListUtil.origin, infoStatus.getOrigin(), "InfoStatus origin must be ConfigurationWatchListUtil.origin");
//     }

//     @Test
//     void addInfo_nullContext_throwsNullPointerException() {
//         Context nullContext = null;
//         String anyMessage = "any";
//         assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(nullContext, anyMessage), "Passing a null Context should result in NPE");
//     }

//     @Test
//     void addInfo_contextWithNullStatusManager_throwsNullPointerException() {
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(null);
//         String msg = "test";
//         assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg), "If Context#getStatusManager() returns null, a NPE should be thrown");
//     }

//     @Test
//     void addInfo_statusManagerThrowsIllegalStateException_propagates() {
//         StatusManager failingManager = mock(StatusManager.class);
//         doThrow(new IllegalStateException("boom")).when(failingManager).add(any(Status.class));
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(failingManager);
//         String msg = "trigger exception";
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void addInfo_veryLongMessage_isStoredWithoutTruncation() {
//         RecordingStatusManager manager = new RecordingStatusManager();
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(manager);
//         String longMessage = "a".repeat(10_000);
//         ConfigurationWatchListUtil.addInfo(context, longMessage);
//         assertEquals(1, manager.getRecorded().size());
//         Status s = manager.getRecorded().get(0);
//         assertTrue(s instanceof InfoStatus);
//         assertEquals(longMessage, ((InfoStatus) s).getMessage(), "The long message should be stored completely");
//     }

//     @Test
//     void addInfo_messageWithSpecialCharacters_isPreserved() {
//         RecordingStatusManager manager = new RecordingStatusManager();
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(manager);
//         String special = "Line1\nLine2☃";
//         ConfigurationWatchListUtil.addInfo(context, special);
//         assertEquals(1, manager.getRecorded().size());
//         Status s = manager.getRecorded().get(0);
//         assertTrue(s instanceof InfoStatus);
//         assertEquals(special, ((InfoStatus) s).getMessage(), "Special characters must be preserved exactly");
//     }

//     @Test
//     void addInfo_dynamicStatusManager_eachCallGetsFreshInstance() {
//         class DynamicContext implements Context {
// 
//             private final List<RecordingStatusManager> managers = new ArrayList<>();
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 RecordingStatusManager m = new RecordingStatusManager();
//                 managers.add(m);
//                 return m;
//             }
// 
//             @Override
//             public String getName() {
//                 return null;
//             }
// 
//             @Override
//             public void setName(String name) {
//             }
// 
//             @Override
//             public void start() {
//             }
// 
//             @Override
//             public void stop() {
//             }
// 
//             @Override
//             public boolean isStarted() {
//                 return false;
//             }
// 
//             @Override
//             public void addStatusListener(StatusListener listener) {
//             }
// 
//             @Override
//             public void removeStatusListener(StatusListener listener) {
//             }
// 
//             @Override
//             public List<StatusListener> getStatusListenerList() {
//                 return null;
//             }
// 
//             @Override
//             public void addInfo(String msg) {
//             }
// 
//             @Override
//             public void addInfo(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public void addWarn(String msg) {
//             }
// 
//             @Override
//             public void addWarn(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public void addError(String msg) {
//             }
// 
//             @Override
//             public void addError(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public void addStatus(Status status) {
//             }
// 
//             @Override
//             public List<Status> getStatusList() {
//                 return null;
//             }
//         }
//         DynamicContext context = new DynamicContext();
//         String msg = "dynamic manager test";
//         ConfigurationWatchListUtil.addInfo(context, msg);
//         assertEquals(1, context.managers.size(), "Exactly one RecordingStatusManager should have been created");
//         RecordingStatusManager used = context.managers.get(0);
//         assertEquals(1, used.getRecorded().size());
//         Status s = used.getRecorded().get(0);
//         assertTrue(s instanceof InfoStatus);
//         assertEquals(msg, ((InfoStatus) s).getMessage());
//     }

//     @Test
//     void addInfo_contextGetStatusManagerThrowsRuntimeException_propagates() {
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenThrow(new RuntimeException("status manager failure"));
//         String msg = "any message";
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg));
//         assertEquals("status manager failure", ex.getMessage());
//     }

//     @Test
//     void addInfo_statusManagerAddThrowsNullPointerException_propagates() {
//         StatusManager manager = mock(StatusManager.class);
//         doThrow(new NullPointerException("null status")).when(manager).add(any(Status.class));
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(manager);
//         String msg = "test";
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg));
//         assertEquals("null status", ex.getMessage());
//     }

//     @Test
//     void addInfo_brokenContextThrowsOnAnyCall_propagatesException() {
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenThrow(new NullPointerException("context failure"));
//         String msg = "irrelevant";
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg));
//         assertEquals("context failure", ex.getMessage());
//     }

//     @Test
//     void addInfo_statusManagerAddThrowsIllegalArgumentException_propagates() {
//         StatusManager manager = mock(StatusManager.class);
//         doThrow(new IllegalArgumentException("bad status")).when(manager).add(any(Status.class));
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(manager);
//         String msg = "invalid";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigurationWatchListUtil.addInfo(context, msg));
//         assertEquals("bad status", ex.getMessage());
//     }
}