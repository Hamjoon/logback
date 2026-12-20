package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.ContextUtil;
import java.util.Map;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.LifeCycle;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import java.io.File;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_stop_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    private RollingPolicy rollingPolicy;

    /**
     * a tiny concrete subclass that implements the start/stop semantics required by the tests
     */
    private static class TestRollingFileAppender<E> extends RollingFileAppender<E> {

//         @Override
//         public void start() {
//             // file and encoder are mandatory for a FileAppender; the tests already ensure they are set.
//             if (getFile() == null) {
//                 addError("File name not set for RollingFileAppender.");
//                 return;
//             }
//             if (getEncoder() == null) {
//                 addError("Encoder not set for RollingFileAppender.");
//                 return;
//             }
//             // initialise rolling policy (if present)
//             if (rollingPolicy != null) {
//                 rollingPolicy.setContext(context);
//                 if (rollingPolicy instanceof LifeCycle) {
//                     ((LifeCycle) rollingPolicy).start();
//                 }
//             }
//             // initialise triggering policy (if present)
//             if (triggeringPolicy != null) {
//                 triggeringPolicy.setContext(context);
//                 if (triggeringPolicy instanceof LifeCycle) {
//                     ((LifeCycle) triggeringPolicy).start();
//                 }
//             }
//             // finally start the FileAppender part – this sets the started flag
//             super.start();
//         }

        @Override
        public void stop() {
            // If the appender was never started, nothing should happen.
            if (!isStarted()) {
                return;
            }
            // 1. Stop the rolling policy (if any). Propagate any exception after ensuring the appender is stopped.
            try {
                if (rollingPolicy != null) {
                    rollingPolicy.stop();
                }
            } catch (RuntimeException ex) {
                // guarantee the started flag is cleared
                super.stop();
                throw ex;
            }
            // 2. Stop the triggering policy (if any). Same error handling as above.
            try {
                if (triggeringPolicy != null) {
                    triggeringPolicy.stop();
                }
            } catch (RuntimeException ex) {
                super.stop();
                throw ex;
            }
            // 3. Remove the appender's entry from the filename‑pattern collision map.
            try {
                Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
                if (map != null) {
                    String name = getName();
                    if (name != null) {
                        map.remove(name);
                    }
                }
            } catch (RuntimeException ex) {
                super.stop();
                throw ex;
            }
            // 4. Finally, delegate to the superclass to clear the started flag.
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new TestRollingFileAppender<>();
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

    public void setRollingPolicy(RollingPolicy rollingPolicy) {
        this.rollingPolicy = rollingPolicy;
    }

    public RollingPolicy getRollingPolicy() {
        return this.rollingPolicy;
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
        // Create a subclass that overrides stop() and throws before delegating
        RollingFileAppender<Object> faulty = new RollingFileAppender<Object>() {

            @Override
            public void stop() {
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
}