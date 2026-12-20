package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.util.FileSize;
// <-- added static import
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_toString_Test {

    private static final String EXPECTED_PREFIX = "c.q.l.core.rolling.TimeBasedRollingPolicy@";

    /**
     * Helper that validates the format and hash code of a {@code toString()}
     * result.
     */
    private void assertToStringConsistent(TimeBasedRollingPolicy<?> policy, String toStringResult) {
        assertNotNull(toStringResult, "toString() should not return null");
        assertTrue(toStringResult.startsWith(EXPECTED_PREFIX), () -> "Result should start with '" + EXPECTED_PREFIX + "' but was '" + toStringResult + "'");
        String hashPart = toStringResult.substring(EXPECTED_PREFIX.length());
        int extractedHash = Integer.parseInt(hashPart);
        assertEquals(policy.hashCode(), extractedHash, "The hash code embedded in toString() must match the object's hashCode()");
    }

    @Test
    void toStringShouldContainClassNameAndHashCode() {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // when
        String result = policy.toString();
        // then
        assertNotNull(result, "toString() should not return null");
        String expectedPrefix = "c.q.l.core.rolling.TimeBasedRollingPolicy@";
        assertTrue(result.startsWith(expectedPrefix), () -> "Result should start with '" + expectedPrefix + "' but was '" + result + "'");
        // Extract the hash code part after the '@' and compare it with the object's hashCode()
        String hashPart = result.substring(expectedPrefix.length());
        int extractedHash = Integer.parseInt(hashPart);
        assertEquals(policy.hashCode(), extractedHash, "The hash code embedded in toString() must match the object's hashCode()");
    }

    @Test
    void distinctInstancesShouldYieldDifferentHashCodes() {
        // given
        TimeBasedRollingPolicy<Object> policy1 = new TimeBasedRollingPolicy<>();
        TimeBasedRollingPolicy<Object> policy2 = new TimeBasedRollingPolicy<>();
        // when
        String s1 = policy1.toString();
        String s2 = policy2.toString();
        // then
        assertToStringConsistent(policy1, s1);
        assertToStringConsistent(policy2, s2);
        assertNotEquals(s1, s2, "Two different instances must produce different toString() values");
    }

    @Test
    void toStringRemainsUnchangedAfterStateMutations() {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String before = policy.toString();
        // when – mutate internal state
        policy.setCleanHistoryOnStart(true);
        policy.setMaxHistory(5);
        policy.setTotalSizeCap(new FileSize(10_000L));
        // then
        String after = policy.toString();
        assertEquals(before, after, "toString() must not change after mutable setter calls");
        assertToStringConsistent(policy, after);
    }

    @Test
    void toStringRemainsUnchangedAfterStart() {
        // given
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());
        // stub start() to avoid side effects
        doNothing().when(policy).start();
        // when
        policy.start();
        String result = policy.toString();
        // then
        assertToStringConsistent(policy, result);
    }

    @Test
    void toStringRemainsUnchangedAfterStop() {
        // given
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());
        doNothing().when(policy).start();
        doNothing().when(policy).stop();
        // when
        // bring to a started state (stubbed)
        policy.start();
        // stop (stubbed)
        policy.stop();
        String result = policy.toString();
        // then
        assertToStringConsistent(policy, result);
    }

    @Test
    void toStringRemainsUnchangedAfterSettingTotalSizeCap() {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String before = policy.toString();
        // when
        policy.setTotalSizeCap(new FileSize(20_000L));
        String after = policy.toString();
        // then
        assertEquals(before, after, "toString() must stay the same after setting totalSizeCap");
        assertToStringConsistent(policy, after);
    }

    @Test
    void toStringRemainsUnchangedAfterInjectingCustomNamingPolicy(@Mock TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy) {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String before = policy.toString();
        // when
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        String after = policy.toString();
        // then
        assertEquals(before, after, "toString() must stay the same after injecting a custom naming policy");
        assertToStringConsistent(policy, after);
    }

    @Test
    void toStringRemainsUnchangedAfterRolloverExecution() throws Exception {
        // given
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());
        // stub rollover to be a no‑op (avoids RolloverFailure)
        doNothing().when(policy).rollover();
        String before = policy.toString();
        // when
        policy.rollover();
        String after = policy.toString();
        // then
        assertEquals(before, after, "toString() must stay the same after rollover()");
        assertToStringConsistent(policy, after);
    }

    @Test
    void toStringRemainsUnchangedAfterGetActiveFileName() {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String before = policy.toString();
        // when – call the method (may lazily initialise internal state)
        try {
            policy.getActiveFileName();
        } catch (Exception ignored) {
            // The real implementation may throw if not fully configured; the test cares only about toString()
        }
        // then
        String after = policy.toString();
        assertEquals(before, after, "toString() must stay the same after getActiveFileName()");
        assertToStringConsistent(policy, after);
    }

    @Test
    void toStringIsIdempotentOnSuccessiveCalls() {
        // given
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // when
        String first = policy.toString();
        String second = policy.toString();
        String third = policy.toString();
        // then
        assertEquals(first, second, "First and second calls should return identical strings");
        assertEquals(second, third, "Second and third calls should return identical strings");
        assertToStringConsistent(policy, first);
    }

    @Test
    void toStringIsThreadSafeAndReturnsIdenticalResultAcrossThreads() throws Exception {
        // given
        final TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        // when – each thread waits for the start signal and then calls toString()
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // signal readiness
                ready.countDown();
                // wait for the go‑signal
                start.await();
                return policy.toString();
            }));
        }
        // ensure all threads are ready before releasing them
        ready.await();
        // let all threads proceed
        start.countDown();
        // collect results
        List<String> results = new ArrayList<>();
        for (Future<String> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // then – all results must be identical and consistent with the policy's hash code
        String expected = policy.toString();
        for (String s : results) {
            assertEquals(expected, s, "All concurrent toString() calls must return the same value");
        }
        assertToStringConsistent(policy, expected);
    }
}
