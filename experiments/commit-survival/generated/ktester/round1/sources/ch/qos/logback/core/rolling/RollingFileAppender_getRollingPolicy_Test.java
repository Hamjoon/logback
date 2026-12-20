package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
// <-- added import
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getRollingPolicy_Test {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * A mock RollingPolicy used in the tests.
     */
    @Mock
    private RollingPolicy mockRollingPolicy;

    /**
     * A simple context – required by the appender but not used directly in the tests.
     */
    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a shared Context for all tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid cross‑test contamination.
        appender = new RollingFileAppender<>();
        // The appender extends FileAppender, which expects an encoder.
        // Using DummyEncoder keeps the setup lightweight.
        Encoder<Object> dummyEncoder = new DummyEncoder<>();
        appender.setEncoder(dummyEncoder);
        appender.setContext(context);
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference; not strictly necessary but clarifies intent.
        // ensure any internal resources are released
        appender.stop();
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the shared context.
        context = null;
    }

    @Test
    void getRollingPolicy_returnsNullWhenNotSet() {
        // GIVEN: a newly created RollingFileAppender with no RollingPolicy configured.
        // (setup performed in @BeforeEach)
        // WHEN
        RollingPolicy result = appender.getRollingPolicy();
        // THEN
        assertNull(result, "Expected getRollingPolicy() to return null when no policy has been set");
    }

    @Test
    void getRollingPolicy_returnsPolicyAfterSet() {
        // GIVEN: a RollingFileAppender with a mocked RollingPolicy injected.
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN
        RollingPolicy result = appender.getRollingPolicy();
        // THEN
        assertNotNull(result, "Expected getRollingPolicy() to return a non‑null policy after setting one");
        assertSame(mockRollingPolicy, result, "Expected getRollingPolicy() to return the exact instance that was set");
    }

    @Test
    void getRollingPolicy_returnsSameInstanceAfterStart() {
        // GIVEN: a RollingFileAppender with a mocked RollingPolicy set and started.
        appender.setRollingPolicy(mockRollingPolicy);
        // start the appender; should not change the policy reference
        appender.start();
        // WHEN
        RollingPolicy result = appender.getRollingPolicy();
        // THEN
        assertSame(mockRollingPolicy, result, "The RollingPolicy instance should remain unchanged after the appender is started");
    }

    @Test
    void getRollingPolicy_returnsNullAfterExplicitClear() {
        // GIVEN: a policy was previously set and then cleared.
        appender.setRollingPolicy(mockRollingPolicy);
        // explicit clear
        appender.setRollingPolicy(null);
        // WHEN
        RollingPolicy result = appender.getRollingPolicy();
        // THEN
        assertNull(result, "Expected getRollingPolicy() to return null after the policy is cleared with setRollingPolicy(null)");
    }

    @Test
    void getRollingPolicy_returnsSecondPolicyWhenSetTwice() {
        // GIVEN: two distinct mock policies are set sequentially.
        RollingPolicy firstPolicy = Mockito.mock(RollingPolicy.class, "firstPolicy");
        RollingPolicy secondPolicy = Mockito.mock(RollingPolicy.class, "secondPolicy");
        appender.setRollingPolicy(firstPolicy);
        // second call should overwrite the first
        appender.setRollingPolicy(secondPolicy);
        // WHEN
        RollingPolicy result = appender.getRollingPolicy();
        // THEN
        assertSame(secondPolicy, result, "The accessor must return the most‑recently set RollingPolicy (secondPolicy)");
        assertNotSame(firstPolicy, result, "The first policy should no longer be referenced after being overwritten");
    }
}
