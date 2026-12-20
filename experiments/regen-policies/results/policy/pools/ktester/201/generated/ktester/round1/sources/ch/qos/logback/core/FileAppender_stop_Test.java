import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;

@ExtendWith(MockitoExtension.class)
class FileAppender_stop_Test {

    /**
     * The appender instance under test – we use a spy so that we can stub
     *  {@code isStarted()} without touching private state.
     */
    private FileAppender<String> appenderSpy;

    /**
     * A mock {@link Context} that will be passed to {@link ContextUtil}.
     */
    private Context mockContext;

    /**
     * Helper subclass that forces {@code stop()} to throw an exception.
     */
    class ThrowingFileAppender extends FileAppender<String> {

        @Override
        public void stop() {
            // Simulate super.stop() throwing before any map handling.
            throw new IllegalStateException("super.stop failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real FileAppender and then spy it.
        FileAppender<String> realAppender = new FileAppender<>();
        realAppender.setContext(mockContext = mock(Context.class));
        realAppender.setName("testAppender");
        appenderSpy = spy(realAppender);
    }

    @Test
    void stop_whenNotStarted_shouldReturnImmediately() {
        // GIVEN – the appender reports that it is not started.
        doReturn(false).when(appenderSpy).isStarted();
        // Mock static ContextUtil – it should never be invoked.
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            // WHEN
            appenderSpy.stop();
            // THEN – verify that ContextUtil.getFilenameCollisionMap was never called.
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void stop_whenStarted_andMapContainsName_shouldRemoveEntry() {
        // GIVEN – appender is started.
        doReturn(true).when(appenderSpy).isStarted();
        // Prepare a mutable map that contains the appender name.
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("testAppender", "someValue");
        // Mock static ContextUtil to return the prepared map.
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
            // WHEN
            appenderSpy.stop();
            // THEN – the entry for the appender name must have been removed.
            assertFalse(collisionMap.containsKey("testAppender"), "Collision map should no longer contain the appender name after stop()");
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andMapIsNull_shouldDoNothing() {
        // GIVEN – appender is started but the collision map is null.
        doReturn(true).when(appenderSpy).isStarted();
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(null);
            // WHEN – should not throw any exception.
            assertDoesNotThrow(() -> appenderSpy.stop());
            // THEN – verify that the static method was called exactly once.
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andNameIsNull_shouldDoNothing() {
        // GIVEN – appender is started but its name is null.
        doReturn(true).when(appenderSpy).isStarted();
        appenderSpy.setName(null);
        // Prepare a map (it will be ignored because name is null).
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("someOtherAppender", "value");
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
            // WHEN – should not throw.
            assertDoesNotThrow(() -> appenderSpy.stop());
            // THEN – map must remain unchanged.
            assertEquals(1, collisionMap.size(), "Collision map should remain unchanged when appender name is null");
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andMapDoesNotContainName_shouldLeaveMapUntouched() {
        // GIVEN – appender is started, map is non‑null but does not contain the appender name.
        doReturn(true).when(appenderSpy).isStarted();
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("anotherAppender", "value");
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(collisionMap);
            // WHEN
            appenderSpy.stop();
            // THEN – map must stay exactly the same.
            assertEquals(1, collisionMap.size(), "Collision map size must stay unchanged when name is absent");
            assertTrue(collisionMap.containsKey("anotherAppender"));
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andMapIsUnmodifiable_shouldPropagateUnsupportedOperationException() {
        // GIVEN – appender is started and the collision map is unmodifiable.
        doReturn(true).when(appenderSpy).isStarted();
        Map<String, String> mutable = new HashMap<>();
        mutable.put("testAppender", "value");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(unmodifiable);
            // WHEN – removal attempts to modify the map → UnsupportedOperationException.
            assertThrows(UnsupportedOperationException.class, () -> appenderSpy.stop(), "stop() should propagate UnsupportedOperationException from unmodifiable map");
            // Verify that ContextUtil was consulted exactly once.
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andContextUtilThrowsSecurityException_shouldPropagateAndNotCallSuperStop() {
        // GIVEN – appender is started and ContextUtil throws a SecurityException.
        doReturn(true).when(appenderSpy).isStarted();
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenThrow(new SecurityException("access denied"));
            // WHEN – the SecurityException must propagate.
            SecurityException thrown = assertThrows(SecurityException.class, () -> appenderSpy.stop(), "SecurityException from ContextUtil must propagate");
            assertEquals("access denied", thrown.getMessage());
            // THEN – verify that ContextUtil was called exactly once.
            mocked.verify(() -> ContextUtil.getFilenameCollisionMap(mockContext), times(1));
        }
    }

    @Test
    void stop_whenStarted_andSuperStopThrowsRuntimeException_shouldPropagate() {
        // GIVEN – appender is started, map is null (so map handling is skipped),
        // and we force the call to super.stop() to throw.
        doReturn(true).when(appenderSpy).isStarted();
        // Use the ThrowingFileAppender defined above.
        ThrowingFileAppender throwingAppender = new ThrowingFileAppender();
        throwingAppender.setContext(mockContext);
        throwingAppender.setName("testAppender");
        FileAppender<String> spy = spy(throwingAppender);
        doReturn(true).when(spy).isStarted();
        // Mock ContextUtil – it should not be consulted because the exception occurs first.
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenameCollisionMap(mockContext)).thenReturn(new HashMap<>());
            // WHEN – stop() should propagate the IllegalStateException.
            IllegalStateException ex = assertThrows(IllegalStateException.class, spy::stop, "Exception from super.stop() must propagate");
            assertEquals("super.stop failed", ex.getMessage());
            // Verify that ContextUtil was not interacted with.
            mocked.verifyNoInteractions();
        }
    }
}
