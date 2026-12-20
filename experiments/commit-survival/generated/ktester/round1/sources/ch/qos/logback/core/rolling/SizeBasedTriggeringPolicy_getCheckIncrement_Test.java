package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_getCheckIncrement_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @Mock
    private Duration // a dummy Duration used for the setter test
    mockDuration;

    @BeforeEach
    void setupBeforeEach() {
        // SizeBasedTriggeringPolicy has a no‑arg constructor, so we can instantiate it directly.
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        policy = null;
    }

    @Test
    void defaultCheckIncrementIsNull() {
        // GIVEN – a freshly created policy (handled in @BeforeEach)
        // WHEN
        Duration result = policy.getCheckIncrement();
        // THEN
        assertNull(result, "The default checkIncrement should be null");
    }

    @Test
    void setCheckIncrementReturnsSameInstance() {
        // GIVEN – a mock Duration (injected by Mockito)
        // WHEN
        policy.setCheckIncrement(mockDuration);
        Duration result = policy.getCheckIncrement();
        // THEN
        assertSame(mockDuration, result, "getCheckIncrement should return the Duration set via setCheckIncrement");
    }

    @Test
    void setCheckIncrementNullClearsValue() {
        // GIVEN – a previously set non‑null Duration
        policy.setCheckIncrement(Duration.buildBySeconds(5));
        // WHEN – we clear it with null
        policy.setCheckIncrement(null);
        Duration result = policy.getCheckIncrement();
        // THEN
        assertNull(result, "Setting checkIncrement to null should clear the value");
    }

    @Test
    void setCheckIncrementOverwritesPreviousValue() {
        // GIVEN – first set to 5 seconds
        Duration fiveSec = Duration.buildBySeconds(5);
        policy.setCheckIncrement(fiveSec);
        assertSame(fiveSec, policy.getCheckIncrement(), "Initial setCheckIncrement should store the 5‑second Duration");
        // WHEN – set again to 10 seconds
        Duration tenSec = Duration.buildBySeconds(10);
        policy.setCheckIncrement(tenSec);
        Duration result = policy.getCheckIncrement();
        // THEN
        assertSame(tenSec, result, "The second call to setCheckIncrement should overwrite the previous value");
    }

    @Test
    void setCheckIncrementZeroIsAllowed() {
        // GIVEN – Duration representing 0 seconds
        Duration zero = Duration.buildBySeconds(0);
        // WHEN
        policy.setCheckIncrement(zero);
        Duration result = policy.getCheckIncrement();
        // THEN
        assertSame(zero, result, "Setting checkIncrement to a zero‑second Duration should be stored and returned unchanged");
    }
}
