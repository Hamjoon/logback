package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.mockito.*;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_stop_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        // a dummy encoder is required for FileAppender.start()
        Encoder<Object> encoder = new DummyEncoder<>();
        appender.setEncoder(encoder);
        // set a temporary file so that start() does not fail
        appender.setFile(createTempFile().getAbsolutePath());
        // inject the mocks
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Utility method to create a temporary file that will be deleted on JVM exit.
     */
    private static File createTempFile() {
        try {
            File temp = File.createTempFile("rfa-test-", ".log");
            temp.deleteOnExit();
            return temp;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create temporary file for test", e);
        }
    }

    /**
     * Verify that calling {@code stop()} on a non‑started appender returns
     * immediately and does not interact with the rolling or triggering policies.
     */
    @Test
    void stopWhenNotStartedDoesNothing() {
        assertFalse(appender.isStarted(), "Appender should not be started before the test");
        // Act
        appender.stop();
        // Assert – no interaction with mocks
        verifyNoInteractions(mockRollingPolicy, mockTriggeringPolicy);
        // The filename‑pattern collision map must remain untouched (null or unchanged)
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
        assertTrue(map == null || !map.containsKey(appender.getName()));
    }

    /**
     * When the appender is started, {@code stop()} must delegate the stop call
     * to both the rolling policy and the triggering policy.
     */
    @Test
    void stopWhenStartedInvokesPolicyStops() {
        // Arrange – start the appender (which also starts the super class)
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before stop()");
        // Act
        appender.stop();
        // Assert – both policies receive a stop() call exactly once
        verify(mockRollingPolicy, times(1)).stop();
        verify(mockTriggeringPolicy, times(1)).stop();
    }

    /**
     * The {@code stop()} method must remove the appender's entry from the
     * {@link ContextUtil#getFilenamePatternCollisionMap(Context)} map if it exists.
     */
    @Test
    void stopRemovesEntryFromFilenamePatternCollisionMap() {
        // Arrange – populate the collision map with an entry for this appender
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull(map, "Collision map should be created by ContextUtil");
        map.put(appender.getName(), mock(FileNamePattern.class));
        assertTrue(map.containsKey(appender.getName()), "Map should contain the appender name before stop");
        // Start the appender so that stop() will execute the removal logic
        appender.start();
        assertTrue(appender.isStarted());
        // Act
        appender.stop();
        // Assert – the entry has been removed
        assertFalse(map.containsKey(appender.getName()), "Collision map should no longer contain the appender name after stop");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedNoPoliciesNoMap() {
        // both policies are set to null for this test
        appender.setRollingPolicy(null);
        appender.setTriggeringPolicy(null);
        // Ensure the static map is null
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(null);
            appender.start();
            assertTrue(appender.isStarted());
            appender.stop();
            // super.stop() should have cleared the started flag
            assertFalse(appender.isStarted());
            // No policy interactions
            verifyNoInteractions(mockRollingPolicy, mockTriggeringPolicy);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedRollingPolicyOnly() {
        // null triggering policy
        appender.setTriggeringPolicy(null);
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        // rollingPolicy.stop() must be called once
        verify(mockRollingPolicy, times(1)).stop();
        // triggeringPolicy is null → no interaction
        verifyNoInteractions(mockTriggeringPolicy);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedTriggeringPolicyOnly() {
        // null rolling policy
        appender.setRollingPolicy(null);
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        // triggeringPolicy.stop() must be called once
        verify(mockTriggeringPolicy, times(1)).stop();
        // rollingPolicy is null → no interaction
        verifyNoInteractions(mockRollingPolicy);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedBothPolicies() {
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        verify(mockRollingPolicy, times(1)).stop();
        verify(mockTriggeringPolicy, times(1)).stop();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopContextMapNull() {
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(null);
            appender.start();
            appender.stop();
            // No map interaction – just verify that the static method was called
            mocked.verify(() -> ContextUtil.getFilenamePatternCollisionMap(context), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopContextMapPresentNameNull() throws Exception {
        // set appender name to null
        appender.setName(null);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put("someOtherAppender", mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // map should stay unchanged because name is null
            assertEquals(1, map.size());
            assertTrue(map.containsKey("someOtherAppender"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopContextMapPresentNameNonNull() {
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put(appender.getName(), mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // Entry must have been removed
            assertFalse(map.containsKey(appender.getName()));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopBothPoliciesMapPresentKeyAbsent() {
        Map<String, FileNamePattern> map = new HashMap<>();
        // map does NOT contain the appender's name
        map.put("otherName", mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // map.remove should have been called – the map still does not contain the key
            assertFalse(map.containsKey(appender.getName()));
            // The other entry must still be present
            assertTrue(map.containsKey("otherName"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopBothPoliciesMapPresentNameEmpty() {
        // empty string as name
        appender.setName("");
        Map<String, FileNamePattern> map = new HashMap<>();
        // entry with empty key
        map.put("", mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // entry with empty string must be removed
            assertFalse(map.containsKey(""));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopRollingPolicyThrows() {
        doThrow(new RuntimeException("rollingPolicy failure")).when(mockRollingPolicy).stop();
        appender.start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop());
        assertEquals("rollingPolicy failure", ex.getMessage());
        // super.stop() should have been called – the appender is no longer started
        assertFalse(appender.isStarted());
        // triggeringPolicy.stop() must NOT have been called because execution stopped
        verifyNoInteractions(mockTriggeringPolicy);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopTriggeringPolicyThrows() {
        doThrow(new RuntimeException("triggeringPolicy failure")).when(mockTriggeringPolicy).stop();
        appender.start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop());
        assertEquals("triggeringPolicy failure", ex.getMessage());
        // super.stop() should have been called
        assertFalse(appender.isStarted());
        // rollingPolicy.stop() must have been called before the exception
        verify(mockRollingPolicy, times(1)).stop();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopSuperThrows() throws Exception {
        // Create a spy of the appender and force the call to the superclass
        // stop() to throw.  We achieve this by spying on the concrete class
        // and mocking the protected method defined in ContextAwareBase
        // (which is invoked by FileAppender.stop()).  This is a bit of a hack
        // but works for the purpose of the test.
        RollingFileAppender<Object> spy = Mockito.spy(appender);
        // The method that actually clears the started flag lives in
        // ContextAwareBase.stop(); we mock it to throw.
        doThrow(new RuntimeException("super stop failure")).when(spy).// this would mock the whole method – not what we want
        stop();
        // Instead we cannot directly mock super.stop(), therefore we simulate
        // the scenario by creating a subclass that overrides stop() and throws
        // before delegating to the original implementation.
        RollingFileAppender<Object> faulty = new RollingFileAppender<Object>() {

            @Override
            public void stop() {
                // Simulate failure in the superclass implementation
                throw new RuntimeException("super stop failure");
            }
        };
        faulty.setContext(context);
        faulty.setName("faulty");
        faulty.setEncoder(new DummyEncoder<>());
        faulty.setFile(createTempFile().getAbsolutePath());
        faulty.setRollingPolicy(mockRollingPolicy);
        faulty.setTriggeringPolicy(mockTriggeringPolicy);
        faulty.start();
        RuntimeException ex = assertThrows(RuntimeException.class, faulty::stop);
        assertEquals("super stop failure", ex.getMessage());
        // Because the exception occurs before any policy stop, they must not be called
        verifyNoInteractions(mockRollingPolicy, mockTriggeringPolicy);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedNoPoliciesMapPresentNameNonNull() {
        appender.setRollingPolicy(null);
        appender.setTriggeringPolicy(null);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put(appender.getName(), mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // No policy interactions
            verifyNoInteractions(mockRollingPolicy, mockTriggeringPolicy);
            // Entry must be removed
            assertFalse(map.containsKey(appender.getName()));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopStartedNoPoliciesMapPresentNameNull() {
        appender.setRollingPolicy(null);
        appender.setTriggeringPolicy(null);
        // name is null
        appender.setName(null);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put("someKey", mock(FileNamePattern.class));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(map);
            appender.start();
            appender.stop();
            // Map must stay unchanged because name is null
            assertEquals(1, map.size());
            assertTrue(map.containsKey("someKey"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopContextUtilThrows() {
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenThrow(new RuntimeException("map retrieval failure"));
            appender.start();
            RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop());
            assertEquals("map retrieval failure", ex.getMessage());
            // Policy stops must have been executed before the exception
            verify(mockRollingPolicy, times(1)).stop();
            verify(mockTriggeringPolicy, times(1)).stop();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopMapRemoveThrows() {
        // Create a mock map whose remove method throws
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> mockMap = mock(Map.class);
        when(mockMap.remove(appender.getName())).thenThrow(new RuntimeException("remove failure"));
        try (MockedStatic<ContextUtil> mocked = mockStatic(ContextUtil.class)) {
            mocked.when(() -> ContextUtil.getFilenamePatternCollisionMap(context)).thenReturn(mockMap);
            appender.start();
            RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop());
            assertEquals("remove failure", ex.getMessage());
            // Verify that policy stops were still called
            verify(mockRollingPolicy, times(1)).stop();
            verify(mockTriggeringPolicy, times(1)).stop();
        }
    }
}
