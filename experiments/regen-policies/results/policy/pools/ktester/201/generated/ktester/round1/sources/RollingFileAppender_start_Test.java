package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_start_Test {

    private RollingFileAppender<Object> appender;

    private ContextBase context;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        appender = new RollingFileAppender<>();
        context = new ContextBase();
        appender.setContext(context);
        appender.setName("testAppender");
        // a dummy file – required for a successful start
        appender.setFile("target/test.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid file‑handle leaks
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("start() should warn and not start when TriggeringPolicy is null")
    void startWithoutTriggeringPolicy() {
        // do NOT set a triggering policy
        // rolling policy is required for a *successful* start, but we are testing the early‑exit path
        appender.start();
        Assertions.assertFalse(appender.isStarted(), "Appender must not be started when no TriggeringPolicy is set");
    }

    @Test
    @DisplayName("start() should warn and not start when TriggeringPolicy is not started")
    void startWithNonStartedTriggeringPolicy() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(false);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // rolling policy is not reached because the triggering policy check fails first
        appender.start();
        Assertions.assertFalse(appender.isStarted(), "Appender must not be started when TriggeringPolicy is not started");
    }

    @Test
    @DisplayName("start() should error and not start when RollingPolicy is null")
    void startWithoutRollingPolicy() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // do NOT set a rolling policy
        appender.start();
        Assertions.assertFalse(appender.isStarted(), "Appender must not be started when no RollingPolicy is set");
    }

    @Test
    @DisplayName("start() should force append=true when append is false")
    void startWithAppendFalseIsForcedToTrue() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // user tries to disable append
        appender.setAppend(false);
        appender.start();
        Assertions.assertTrue(appender.isStarted(), "Appender should start successfully");
        Assertions.assertTrue(appender.isAppend(), "Appender must have append=true after start when it was initially false");
    }

    @Test
    @DisplayName("start() should error and not start in prudent mode when compression is enabled")
    void startPrudentModeWithCompressionNotAllowed() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        // Use ZIP as a non‑NONE compression mode (ZIP is defined in the enum)
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.ZIP);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setPrudent(true);
        // prudent mode forces the file property to null – we let the appender handle it
        appender.setFile("someFile.log");
        appender.start();
        Assertions.assertFalse(appender.isStarted(), "Appender must not start in prudent mode when compression is not NONE");
    }

    @Test
    @DisplayName("start() succeeds when all pre‑conditions are met")
    void startSuccessful() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // ensure append is true (default) and prudent mode is off
        appender.setAppend(true);
        appender.setPrudent(false);
        appender.start();
        Assertions.assertTrue(appender.isStarted(), "Appender should be started when all conditions are satisfied");
        // verify that the underlying FileAppender was also started (indirectly via isStarted)
        Assertions.assertNotNull(appender.getFile(), "File property should be retained after a successful start");
    }

//     @Test
//     @DisplayName("start() aborts with error when previous rolling appenders collide")
//     void startCollisionWithPreviousRollingAppenders() throws Exception {
//         // Use reflection to force the private method to return true
//         RollingFileAppender<Object> spy = spy(appender);
//         // make the private method accessible and stub its return value
//         Method collisionMethod = RollingFileAppender.class.getDeclaredMethod("checkForCollisionsInPreviousRollingFileAppenders");
//         collisionMethod.setAccessible(true);
//         // replace the method body by using a spy that returns true when invoked
//         doReturn(true).when(spy).checkForCollisionsInPreviousRollingFileAppenders();
//         // set required pre‑conditions so that we reach the collision check
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         spy.setTriggeringPolicy(mockTriggeringPolicy);
//         // rolling policy is not needed because we abort earlier
//         spy.start();
//         assertFalse(spy.isStarted(), "Appender must not start when a collision is detected");
//     }

//     @Test
//     @DisplayName("start() aborts with error when file‑pattern collision is detected")
//     void startFilePatternCollision() throws Exception {
//         // Force the private method that checks file‑pattern collisions to return true
//         RollingFileAppender<Object> spy = spy(appender);
//         Method patternMethod = RollingFileAppender.class.getDeclaredMethod("checkForFileAndPatternCollisions");
//         patternMethod.setAccessible(true);
//         doReturn(true).when(spy).checkForFileAndPatternCollisions();
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         spy.setTriggeringPolicy(mockTriggeringPolicy);
//         // also need a rolling policy to get past the earlier null‑check
//         when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         spy.setRollingPolicy(mockRollingPolicy);
//         spy.start();
//         assertFalse(spy.isStarted(), "Appender must not start when file‑pattern collision is reported");
//     }

    @Test
    @DisplayName("start() clears file property in prudent mode when rawFileProperty() is non‑null")
    void startPrudentClearsFileProperty() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setPrudent(true);
        // file is non‑null before start
        appender.setFile("someFile.log");
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start after clearing file property");
        assertNull(appender.getFile(), "File property must be null after prudent‑mode clearing");
    }

    @Test
    @DisplayName("start() does not warn about clearing file when rawFileProperty() is already null")
    void startPrudentWithNullFileProperty() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setPrudent(true);
        // explicitly set file to null before start
        appender.setFile(null);
        // No warning should be emitted – we verify that start still succeeds
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start when file property is already null");
    }

    @Test
    @DisplayName("start() proceeds without warning when append flag is already true")
    void startAppendAlreadyTrueNoWarning() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // ensure append is true (default) – we also capture logs to verify no warning
        appender.setAppend(true);
        // Use a spy to verify that the warning about mandatory append mode is NOT called
        RollingFileAppender<Object> spy = spy(appender);
        spy.start();
        // The private field 'append' stays true and no warning was logged
        assertTrue(spy.isAppend(), "Append flag must remain true");
        // verify that the warning method addWarn was never called with the specific text
        verify(spy, never()).addWarn(contains("Append mode is mandatory"));
    }

    @Test
    @DisplayName("currentlyActiveFile is correctly set after a successful start")
    void startSetsCurrentlyActiveFile() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setAppend(true);
        appender.setPrudent(false);
        // use a known file name
        String testFile = "target/activeFile.log";
        appender.setFile(testFile);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Use reflection to read the private field
        try {
            Field field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
            field.setAccessible(true);
            File activeFile = (File) field.get(appender);
            assertNotNull(activeFile, "currentlyActiveFile must not be null after start");
            assertEquals(new File(testFile).getAbsolutePath(), activeFile.getAbsolutePath(), "currentlyActiveFile should point to the configured file");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while accessing currentlyActiveFile: " + e.getMessage());
        }
    }

//     @Test
//     @DisplayName("initializeLengthCounter() is invoked exactly once during start")
//     void startInvokesInitializeLengthCounter() throws Exception {
//         // Spy on the appender so we can verify private method invocation
//         RollingFileAppender<Object> spy = spy(appender);
//         // Stub the private method to do nothing but allow verification
//         Method initMethod = RollingFileAppender.class.getDeclaredMethod("initializeLengthCounter");
//         initMethod.setAccessible(true);
//         doNothing().when(spy).initializeLengthCounter();
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
//         spy.setTriggeringPolicy(mockTriggeringPolicy);
//         spy.setRollingPolicy(mockRollingPolicy);
//         spy.start();
//         // Verify that the private method was called exactly once
//         verify(spy, times(1)).initializeLengthCounter();
//     }

    @Test
    @DisplayName("super.start() is invoked after all checks pass")
    void startInvokesSuperStart() {
        // Spy on the concrete appender to verify that FileAppender.start() is called
        RollingFileAppender<Object> spy = spy(appender);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        spy.setTriggeringPolicy(mockTriggeringPolicy);
        spy.setRollingPolicy(mockRollingPolicy);
        spy.start();
        // FileAppender.start() ultimately sets the started flag; we can assert that
        assertTrue(spy.isStarted(), "Superclass start() should have been invoked, marking the appender as started");
    }

    @Test
    @DisplayName("start() throws NullPointerException when getFile() returns null")
    void startThrowsWhenFileIsNull() {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockRollingPolicy.getCompressionMode()).thenReturn(CompressionMode.NONE);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // explicitly set the file property to null (prudent mode may also do this)
        appender.setFile(null);
        // Expect NPE because new File(null) is attempted after all checks
        assertThrows(NullPointerException.class, () -> appender.start(), "Calling start() with a null file property should throw NullPointerException");
    }
}