package ch.qos.logback.core;

import ch.qos.logback.core.spi.LogbackLock;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_getConfigurationLock_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises the lock.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

    @Test
    void getConfigurationLockShouldNotBeNull() {
        // The lock must be instantiated during ContextBase construction.
        Object lock = context.getConfigurationLock();
        assertNotNull(lock, "Configuration lock must not be null");
    }

    @Test
    void getConfigurationLockShouldBeInstanceOfLogbackLock() {
        // Verify the concrete type of the returned object.
        Object lock = context.getConfigurationLock();
        assertTrue(lock instanceof LogbackLock, "Configuration lock should be an instance of LogbackLock");
    }

    @Test
    void getConfigurationLockShouldReturnSameInstanceOnRepeatedCalls() {
        // Repeated invocations on the same ContextBase must return the exact same object.
        Object first = context.getConfigurationLock();
        Object second = context.getConfigurationLock();
        assertSame(first, second, "Repeated calls must return the same lock instance");
    }

    @Test
    void getConfigurationLockShouldBeDistinctAcrossDifferentContextInstances() {
        // Two independently created ContextBase objects must each own their own lock.
        ContextBase anotherContext = new ContextBase();
        Object lockFromFirst = context.getConfigurationLock();
        Object lockFromSecond = anotherContext.getConfigurationLock();
        assertNotSame(lockFromFirst, lockFromSecond, "Different ContextBase instances must have distinct LogbackLock objects");
    }
}