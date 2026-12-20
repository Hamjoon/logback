package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import static org.mockito.ArgumentMatchers.anyString;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_Test {

    /**
     * Instance under test.
     */
    private TimeBasedRollingPolicy<String> rollingPolicy;

    /**
     * Mocked dependent policy used for verification.
     */
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<String> mockTriggeringPolicy;

    /**
     * Simple concrete subclass – no extra behaviour required.
     */
    static class CustomPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<String> {

        @Override
        public boolean isTriggeringEvent(File file, String filename) {
            // For the test suite we do not need any real triggering logic.
            return false;
        }
    }

    /**
     * Concrete subclass that exposes mutable internal state for a test.
     */
    static class MutablePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<String> {

        private int state = 0;

        public void setState(int s) {
            this.state = s;
        }

        public int getState() {
            return state;
        }

        @Override
        public boolean isTriggeringEvent(File file, String filename) {
            // No real triggering logic required for the tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test.
        rollingPolicy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC in long‑running suites.
        rollingPolicy = null;
    }

    @Test
    void getterReturnsNullWhenPolicyNotSet() {
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNull(result, "Expected getter to return null when no policy has been set");
    }

    @Test
    void getterReturnsPolicyThatWasSet() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        TimeBasedFileNamingAndTriggeringPolicy<String> result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull(result, "Getter should not return null after a policy has been set");
        assertSame(mockTriggeringPolicy, result, "Getter should return the exact instance that was set via the setter");
    }

    @Test
    void getterReturnsNullAfterSettingPolicyToNull() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        var result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNull(result, "Getter should return null after the policy has been cleared");
    }

    /* --------------------------------------------------------------
     *  3. Lifecycle interaction (start / stop)
     * -------------------------------------------------------------- */
    @Test
    void getterUnchangedAfterStart() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        var spyPolicy = Mockito.spy(rollingPolicy);
        Mockito.doNothing().when(spyPolicy).start();
        spyPolicy.start();
        var result = spyPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(mockTriggeringPolicy, result, "Getter must still return the original policy after start()");
    }

    @Test
    void getterUnchangedAfterStop() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        var spyPolicy = Mockito.spy(rollingPolicy);
        Mockito.doNothing().when(spyPolicy).stop();
        spyPolicy.stop();
        var result = spyPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(mockTriggeringPolicy, result, "Getter must still return the original policy after stop()");
    }

    /* --------------------------------------------------------------
     *  4. Reference integrity
     * -------------------------------------------------------------- */
    @Test
    void getterReturnsExactReference() {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        var result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(mockTriggeringPolicy, result, "The returned reference must be identical (==) to the stored one");
    }

    /* --------------------------------------------------------------
     *  5. Policy replacement scenarios
     * -------------------------------------------------------------- */
    @Test
    void getterReflectsPolicyReplacement() {
        var firstPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(firstPolicy);
        var secondPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(secondPolicy);
        var result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(secondPolicy, result, "Getter must return the most recently set policy instance");
    }

    @Test
    void getterReturnsNullAfterClearingPreviouslySetPolicy() {
        var initialPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(initialPolicy);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter should return null after the policy has been cleared");
    }

    /* --------------------------------------------------------------
     *  6. Policy after lifecycle changes + replacement
     * -------------------------------------------------------------- */
    @Test
    void getterAfterStartAndPolicyReplacement() {
        var beforeStartPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(beforeStartPolicy);
        var spy = Mockito.spy(rollingPolicy);
        Mockito.doNothing().when(spy).start();
        spy.start();
        var afterStartPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        spy.setTimeBasedFileNamingAndTriggeringPolicy(afterStartPolicy);
        assertSame(afterStartPolicy, spy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must return the newly set policy after start()");
    }

    @Test
    void getterAfterStopAndPolicyCleared() {
        var beforeStopPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(beforeStopPolicy);
        var spy = Mockito.spy(rollingPolicy);
        Mockito.doNothing().when(spy).stop();
        spy.stop();
        spy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        assertNull(spy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must return null after the policy is cleared post‑stop");
    }

    /* --------------------------------------------------------------
     *  7. Operational method calls (rollover, renameRawAndAsyncCompress)
     * -------------------------------------------------------------- */
    @Test
    void getterUnchangedAfterRollover() throws Exception {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        var spy = Mockito.spy(rollingPolicy);
        Mockito.doNothing().when(spy).rollover();
        spy.rollover();
        assertSame(mockTriggeringPolicy, spy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must still return the original policy after rollover()");
    }

    @Test
    void getterUnchangedAfterRenameRawAndAsyncCompress() throws Exception {
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        var spy = Mockito.spy(rollingPolicy);
        Future<?> dummyFuture = CompletableFuture.completedFuture(null);
        Mockito.doReturn(dummyFuture).when(spy).renameRawAndAsyncCompress(anyString(), anyString());
        spy.renameRawAndAsyncCompress("compressedFile", "innerEntry");
        assertSame(mockTriggeringPolicy, spy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must still return the original policy after renameRawAndAsyncCompress()");
    }

    @Test
    void getterReturnsCustomSubclassInstance() {
        var customPolicy = Mockito.mock(CustomPolicy.class);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(customPolicy);
        var result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(customPolicy, result, "Getter must return the exact subclass instance supplied");
        assertTrue(result instanceof CustomPolicy, "Returned instance should preserve its runtime type (CustomPolicy)");
    }

    @Test
    void getterReturnsSpyPolicyUnmodified() {
        var realPolicy = new CustomPolicy();
        var spyPolicy = Mockito.spy(realPolicy);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(spyPolicy);
        var result = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(spyPolicy, result, "Getter must return the spy instance unchanged");
        assertTrue(Mockito.mockingDetails(result).isSpy(), "Returned instance should still be a Mockito spy");
    }

    @Test
    void getterReflectsMutatedInternalState() {
        var mutablePolicy = new MutablePolicy();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mutablePolicy);
        var retrieved = (MutablePolicy) rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        retrieved.setState(42);
        var after = (MutablePolicy) rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertSame(mutablePolicy, after, "Getter must return the same reference after mutation");
        assertEquals(42, after.getState(), "Mutations performed on the stored policy must be visible through subsequent getter calls");
    }
}
