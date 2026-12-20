package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getRollingPolicy_Test {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * A mock {@link RollingPolicy} used for verification.
     */
    @Mock
    private RollingPolicy mockPolicy;

    /**
     * Temporary file used as the target log file for the appender.
     */
    private Path tempFilePath;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh appender instance for each test to avoid cross‑test contamination.
        appender = new RollingFileAppender<>();
        // Initialise a temporary file so that the appender can be started.
        tempFilePath = Files.createTempFile("rolling-file-appender-test", ".log");
        appender.setFile(tempFilePath.toString());
        // The appender does not need a Context for the getRollingPolicy() method,
        // but we initialise one to keep the object in a valid state should other
        // internal checks be triggered inadvertently.
        appender.setContext(new ContextBase());
        // ----- IMPORTANT STUBS -----
        // RollingFileAppender.start() expects the RollingPolicy to be started.
        // The mock would otherwise return false for isStarted(), preventing the
        // appender from entering the STARTED state. We therefore stub the mock
        // to behave as a started policy.
        // Using lenient stubbing prevents UnnecessaryStubbingException for tests
        // that never invoke appender.start().
        Mockito.lenient().doNothing().when(mockPolicy).start();
        Mockito.lenient().when(mockPolicy.isStarted()).thenReturn(true);
        // -------------------------------------------------
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the appender is stopped after each test to release any file handles
        // that might have been opened if a test inadvertently started the appender.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        // Delete the temporary file created for the test.
        if (tempFilePath != null) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    @Test
    void getRollingPolicy_ShouldReturnNull_WhenNoPolicySet() {
        // Given: a freshly created RollingFileAppender with no rolling policy configured.
        // When:
        RollingPolicy result = appender.getRollingPolicy();
        // Then:
        assertNull(result, "RollingPolicy should be null before any policy is set");
    }

    @Test
    void getRollingPolicy_ShouldReturnPolicy_ThatWasSet() {
        // Given:
        appender.setRollingPolicy(mockPolicy);
        // When:
        RollingPolicy result = appender.getRollingPolicy();
        // Then:
        assertNotNull(result, "RollingPolicy should not be null after being set");
        assertSame(mockPolicy, result, "Returned RollingPolicy should be the exact instance that was set");
    }

    @Test
    void getRollingPolicy_ShouldReturnSameInstance_AfterAppenderStart() {
        // Given:
        appender.setRollingPolicy(mockPolicy);
        // Starting the appender should not alter the reference returned by getRollingPolicy().
        appender.start();
        // When:
        RollingPolicy result = appender.getRollingPolicy();
        // Then:
        assertSame(mockPolicy, result, "RollingPolicy reference must remain unchanged after appender start");
        assertTrue(appender.isStarted(), "Appender should be started");
    }

    @Test
    void getRollingPolicy_ShouldReturnNull_AfterPolicyIsCleared() {
        // Given:
        appender.setRollingPolicy(mockPolicy);
        // Simulate clearing the policy by setting it to null (public API permits this).
        appender.setRollingPolicy(null);
        // When:
        RollingPolicy result = appender.getRollingPolicy();
        // Then:
        assertNull(result, "RollingPolicy should be null after being cleared");
    }

    @Test
    void getRollingPolicy_ShouldReturnNewPolicy_AfterReplacement() {
        // Given: set an initial policy
        RollingPolicy firstPolicy = mockPolicy;
        appender.setRollingPolicy(firstPolicy);
        // When: replace it with a different mock instance
        RollingPolicy secondPolicy = org.mockito.Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(secondPolicy);
        // Then:
        RollingPolicy result = appender.getRollingPolicy();
        assertSame(secondPolicy, result, "After replacement, getRollingPolicy should return the new instance");
        assertNotSame(firstPolicy, result, "The new instance must differ from the original one");
    }

    @Test
    void getRollingPolicy_ShouldReturnSameInstance_AfterAppenderStop() {
        // Given: set a policy and start the appender
        appender.setRollingPolicy(mockPolicy);
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // When: stop the appender
        appender.stop();
        // Then: the stored policy reference must stay the same
        RollingPolicy result = appender.getRollingPolicy();
        assertSame(mockPolicy, result, "RollingPolicy reference must remain unchanged after appender stop");
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }
}
