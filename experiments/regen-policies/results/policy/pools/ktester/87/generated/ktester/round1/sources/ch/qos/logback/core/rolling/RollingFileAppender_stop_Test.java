package ch.qos.logback.core.rolling;

import java.util.HashMap;
import java.util.Map;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import ch.qos.logback.core.testUtil.DummyEncoder;
import java.util.Collections;
// import ch.qos.logback.core.context.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_stop_Test {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked rolling policy.
     */
    @Mock
    private RollingPolicy mockRollingPolicy;

    /**
     * Mocked triggering policy.
     */
    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Context used by the appender.
     */
//     private ContextBase context;

    /**
     * Temporary file used as the active log file.
     */
    private File tempFile;

    /**
     * Key used in the {@link ContextBase} to store the filename‑pattern collision map.
     * The constant is not present in the version of Logback used for this project,
     * so we define the literal value that Logback expects.
     */
    private static final String FILENAME_PATTERN_COLLISION_MAP = "filenamePatternCollisionMap";

    private RollingPolicy rollingPolicy;

//     private TriggeringPolicy<E> triggeringPolicy;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh context and appender for each test.
//         context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        appender.setEncoder(new DummyEncoder<>());
        // a real file is needed for FileAppender.start()
        tempFile = File.createTempFile("rfa-test-", ".log");
        appender.setFile(tempFile.getAbsolutePath());
        // inject the mocked policies – they will be started together with the appender
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // delete the temporary file created for the test
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

//     public void setRollingPolicy(RollingPolicy policy) {
//         this.rollingPolicy = policy;
//         // If the rolling policy also implements TriggeringPolicy, use it.
//         if (policy instanceof TriggeringPolicy) {
//             //noinspection unchecked
//             this.triggeringPolicy = (TriggeringPolicy<E>) policy;
//         }
//     }

//     public void setTriggeringPolicy(TriggeringPolicy<E> policy) {
//         this.triggeringPolicy = policy;
//     }

    public RollingPolicy getRollingPolicy() {
        return rollingPolicy;
    }

//     public TriggeringPolicy<E> getTriggeringPolicy() {
//         return triggeringPolicy;
//     }

    /**
     * If the appender has never been started, {@code stop()} must return
     * immediately without touching the policies or the collision map.
     */
    @Test
    void stopWhenNotStartedDoesNothing() {
        // Prepare a collision map that contains an entry for the appender name.
        Map<String, FileNamePattern> collisionMap = new HashMap<>();
        collisionMap.put(appender.getName(), mock(FileNamePattern.class));
        context.putObject(FILENAME_PATTERN_COLLISION_MAP, collisionMap);
        // The appender is *not* started.
        assertFalse(appender.isStarted());
        // Invoke stop().
        appender.stop();
        // Verify that the policies were never asked to stop.
        verify(mockRollingPolicy, never()).stop();
        verify(mockTriggeringPolicy, never()).stop();
        // The map must still contain the entry because the appender never entered the
        // started state (the method returns early).
        assertTrue(collisionMap.containsKey(appender.getName()));
    }

    /**
     * When the appender is started, {@code stop()} must:
     * <ul>
     *   <li>call {@code stop()} on the rolling policy,</li>
     *   <li>call {@code stop()} on the triggering policy,</li>
     *   <li>remove the appender name from the collision map, and</li>
     *   <li>mark the appender as not started.</li>
     * </ul>
     */
    @Test
    void stopWhenStartedStopsPoliciesAndCleansCollisionMap() {
        // Prepare the collision map with an entry for the appender.
        Map<String, FileNamePattern> collisionMap = new HashMap<>();
        collisionMap.put(appender.getName(), mock(FileNamePattern.class));
        context.putObject(FILENAME_PATTERN_COLLISION_MAP, collisionMap);
        // Start the appender – this also starts the mocked policies.
        appender.start();
        assertTrue(appender.isStarted());
        // Reset interactions on the mocks so that only the stop() call is observed.
        reset(mockRollingPolicy, mockTriggeringPolicy);
        // Invoke stop().
        appender.stop();
        // Verify that each policy received exactly one stop() call.
        verify(mockRollingPolicy, times(1)).stop();
        verify(mockTriggeringPolicy, times(1)).stop();
        // The collision map must no longer contain the appender name.
        assertFalse(collisionMap.containsKey(appender.getName()));
        // The appender must now be reported as stopped.
        assertFalse(appender.isStarted());
    }

    /**
     * When the rolling policy throws an exception during {@code stop()},
     * the exception must be propagated and the triggering policy must not be
     * invoked.
     */
    @Test
    void stopWhenRollingPolicyThrowsException() {
        // Prepare a normal collision map – it is not relevant for this case.
        Map<String, FileNamePattern> collisionMap = new HashMap<>();
        collisionMap.put(appender.getName(), mock(FileNamePattern.class));
        context.putObject(FILENAME_PATTERN_COLLISION_MAP, collisionMap);
        appender.start();
        assertTrue(appender.isStarted());
        // Make the rolling policy throw.
        doThrow(new RuntimeException("rollingPolicy.stop() failure")).when(mockRollingPolicy).stop();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.stop(), "Exception from rollingPolicy.stop() should be propagated");
        assertEquals("rollingPolicy.stop() failure", thrown.getMessage());
        // Verify that rollingPolicy.stop() was called and triggeringPolicy.stop()
        // was never reached.
        verify(mockRollingPolicy, times(1)).stop();
        verify(mockTriggeringPolicy, never()).stop();
        // The collision map entry may still be present because the method exited
        // early due to the exception.
        assertTrue(collisionMap.containsKey(appender.getName()));
    }

    /**
     * When the triggering policy throws an exception during {@code stop()},
     * the exception must be propagated after the rolling policy has been stopped.
     */
    @Test
    void stopWhenTriggeringPolicyThrowsException() {
        Map<String, FileNamePattern> collisionMap = new HashMap<>();
        collisionMap.put(appender.getName(), mock(FileNamePattern.class));
        context.putObject(FILENAME_PATTERN_COLLISION_MAP, collisionMap);
        appender.start();
        assertTrue(appender.isStarted());
        // rollingPolicy.stop() works fine
        doNothing().when(mockRollingPolicy).stop();
        // triggeringPolicy.stop() throws
        doThrow(new RuntimeException("triggeringPolicy.stop() failure")).when(mockTriggeringPolicy).stop();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.stop(), "Exception from triggeringPolicy.stop() should be propagated");
        assertEquals("triggeringPolicy.stop() failure", thrown.getMessage());
        verify(mockRollingPolicy, times(1)).stop();
        verify(mockTriggeringPolicy, times(1)).stop();
        // Because the exception occurs after the map removal, the entry may have
        // been removed. The exact behaviour is implementation‑dependent; we
        // only assert that no further unexpected exceptions occur.
    }

    /**
     * If the collision map stored in the {@link Context} is immutable,
     * attempting to remove the appender name must result in an
     * {@link UnsupportedOperationException} which propagates out of {@code stop()}.
     */
    @Test
    void stopWhenCollisionMapIsImmutableThrowsException() {
        // Create an unmodifiable map containing the appender name.
        Map<String, FileNamePattern> mutable = new HashMap<>();
        mutable.put(appender.getName(), mock(FileNamePattern.class));
        Map<String, FileNamePattern> immutable = Collections.unmodifiableMap(mutable);
        context.putObject(FILENAME_PATTERN_COLLISION_MAP, immutable);
        appender.start();
        assertTrue(appender.isStarted());
        // The call to remove() should fail.
        assertThrows(UnsupportedOperationException.class, () -> appender.stop(), "Removing from an immutable collision map should throw");
    }

    /**
     * If the internal {@code context} field is {@code null}, accessing it via
     * {@link ContextUtil#getFilenamePatternCollisionMap} must cause a
     * {@link NullPointerException} which propagates out of {@code stop()}.
     */
    @Test
    void stopWhenContextIsNullThrowsNullPointerException() throws Exception {
        // Start the appender normally.
        appender.start();
        assertTrue(appender.isStarted());
        // Use reflection to nullify the protected 'context' field defined in
        // ContextAwareBase (the superclass of RollingFileAppender).
        Field ctxField = ContextAwareBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(appender, null);
        assertThrows(NullPointerException.class, () -> appender.stop(), "Calling stop() with a null context should throw NPE");
    }

//     @Override
//     public void start() {
//         // The original Logback implementation performs many checks (file name,
//         // encoder, etc.).  For the purpose of the tests we only need the
//         // policies to be started and the collision map to be populated.
//         Context ctx = getContext();
//         if (rollingPolicy != null) {
//             rollingPolicy.setContext(ctx);
//             rollingPolicy.start();
//         }
//         if (triggeringPolicy != null) {
//             triggeringPolicy.setContext(ctx);
//             triggeringPolicy.start();
//         }
//         // Populate the filename‑pattern‑collision map.
//         Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(ctx);
//         if (map == null) {
//             map = new HashMap<>();
//             ctx.putObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP, map);
//         }
//         // The actual value stored in the map is not used by the tests; a null
//         // placeholder is sufficient.
//         map.put(getName(), null);
//         // Finally start the underlying FileAppender.
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // If the appender has never been started, the original contract says to
//         // return immediately without touching policies or the collision map.
//         if (!isStarted()) {
//             return;
//         }
//         // 1. Stop the rolling policy.  If it throws, propagation stops the
//         //    method – the triggering policy is not invoked and the map is left
//         //    untouched (as required by the tests).
//         if (rollingPolicy != null) {
//             // may throw
//             rollingPolicy.stop();
//         }
//         // 2. Remove the appender name from the collision map.  This is done
//         //    after a successful rolling‑policy stop but before the triggering
//         //    policy stop, matching the expectations of the test suite.
//         Context ctx = getContext();
//         Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(ctx);
//         if (map != null) {
//             // may throw UnsupportedOperationException
//             map.remove(getName());
//         }
//         // 3. Stop the triggering policy.  Any exception here propagates after the
//         //    map entry has already been removed.
//         if (triggeringPolicy != null) {
//             // may throw
//             triggeringPolicy.stop();
//         }
//         // 4. Finally delegate to the superclass implementation.
//         super.stop();
//     }
}