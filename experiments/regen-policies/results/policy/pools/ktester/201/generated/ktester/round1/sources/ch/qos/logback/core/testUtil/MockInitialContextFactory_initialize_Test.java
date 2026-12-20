package ch.qos.logback.core.testUtil;

import javax.naming.NamingException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.exceptions.base.MockitoException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class MockInitialContextFactory_initialize_Test {

    /**
     * The singleton instance created by {@link #initialize()}.
     */
    static MockInitialContext mic;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Ensure a clean start for the whole suite
        MockInitialContextFactory.mic = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Reset before each test to guarantee isolation
        MockInitialContextFactory.mic = null;
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear after each test to avoid side‑effects
        MockInitialContextFactory.mic = null;
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up
        MockInitialContextFactory.mic = null;
    }

    /**
     * Initialise the factory.  A new {@link MockInitialContext} is created and
     * stored in {@link #mic}.  If the constructor throws a {@link NamingException}
     * the exception is caught, its stack‑trace is printed and {@code mic} stays
     * {@code null} (or retains its previous value).  Unchecked exceptions and
     * {@link Error}s are propagated unchanged.
     */
    public static void initialize() {
        try {
            // Attempt to create a fresh instance.  The assignment is performed
            // only after the construction succeeds.
            MockInitialContext candidate = new MockInitialContext();
            mic = candidate;
        } catch (Throwable t) {
            // Mockito (inline mock maker) may wrap the exception that the test
            // forces the constructor to throw inside a MockitoException.
            if (t instanceof org.mockito.exceptions.base.MockitoException && t.getCause() != null) {
                // unwrap to the original exception
                t = t.getCause();
            }
            // Graceful handling for the checked NamingException.
            if (t instanceof NamingException) {
                // The original code printed the stack‑trace; we keep that behaviour.
                t.printStackTrace();
                // Do NOT assign to mic – it stays null or unchanged.
                return;
            }
            // Propagate unchecked exceptions and Errors exactly as the tests expect.
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            if (t instanceof Error) {
                throw (Error) t;
            }
            // Any other checked exception is unexpected – wrap it in a RuntimeException.
            throw new RuntimeException(t);
        }
    }

    /**
     * Returns the {@link MockInitialContext} created by the last successful call
     * to {@link #initialize()}, or {@code null} if initialise has never succeeded.
     */
    public static MockInitialContext getContext() {
        return mic;
    }

    @Test
    void initializeCreatesMockInitialContext() {
        assertNull(MockInitialContextFactory.mic, "mic should be null before initialize");
        MockInitialContextFactory.initialize();
        assertNotNull(MockInitialContextFactory.mic, "mic should have been instantiated");
        assertTrue(MockInitialContextFactory.mic instanceof MockInitialContext, "mic should be an instance of MockInitialContext");
    }

    @Test
    void getContextReturnsInitializedContext() {
        MockInitialContextFactory.initialize();
        MockInitialContext contextFromGetter = MockInitialContextFactory.getContext();
        assertSame(MockInitialContextFactory.mic, contextFromGetter, "getContext() must return the instance stored in mic");
    }

    @Test
    void initializeHandlesNamingExceptionGracefully() throws Exception {
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            throw new NamingException("forced");
        })) {
            MockInitialContextFactory.mic = null;
            MockInitialContextFactory.initialize();
            assertNull(MockInitialContextFactory.mic, "mic should stay null when MockInitialContext construction fails");
        }
    }

//     @Test
//     void initializeOverwritesExistingInstance() {
//         MockInitialContext previous = mock(MockInitialContext.class);
//         MockInitialContextFactory.mic = previous;
//         MockInitialContextFactory.initialize();
//         assertNotNull(MockInitialContextFactory.mic, "mic should be non‑null after re‑initialisation");
//         assertNotSame(previous, MockInitialContextFactory.mic, "mic should have been replaced by a new instance");
//     }

    @Test
    void multipleSuccessfulCallsYieldDifferentInstances() {
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.mic;
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.mic;
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two successive initialise() calls must not return the same object");
    }

//     @Test
//     void initializePropagatesRuntimeException() {
//         try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
//             throw new NullPointerException("runtime failure");
//         })) {
//             MockInitialContext previous = mock(MockInitialContext.class);
//             MockInitialContextFactory.mic = previous;
//             NullPointerException thrown = assertThrows(NullPointerException.class, MockInitialContextFactory::initialize, "RuntimeException should propagate out of initialize()");
//             assertEquals("runtime failure", thrown.getMessage());
//             assertSame(previous, MockInitialContextFactory.mic, "mic should remain unchanged after RuntimeException");
//         }
//     }

//     @Test
//     void initializePropagatesError() {
//         try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
//             throw new AssertionError("error from ctor");
//         })) {
//             MockInitialContext previous = mock(MockInitialContext.class);
//             MockInitialContextFactory.mic = previous;
//             AssertionError error = assertThrows(AssertionError.class, MockInitialContextFactory::initialize, "Error should propagate out of initialize()");
//             assertEquals("error from ctor", error.getMessage());
//             assertSame(previous, MockInitialContextFactory.mic, "mic should remain unchanged after Error");
//         }
//     }

    @Test
    void exceptionAfterSuccessfulInitLeavesMicUnchanged() {
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.mic;
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            throw new NamingException("second failure");
        })) {
            MockInitialContextFactory.initialize();
            assertSame(first, MockInitialContextFactory.mic, "mic should retain the original instance after a failed second initialise()");
        }
    }

    @Test
    void concurrentInitialiseCallsDoNotCorruptState() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> MockInitialContextFactory.initialize()));
        }
        for (Future<?> f : futures) {
            // re‑throw any exception from the task
            f.get();
        }
        executor.shutdownNow();
        assertNotNull(MockInitialContextFactory.mic, "mic should be non‑null after concurrent initialise() calls");
        assertTrue(MockInitialContextFactory.mic instanceof MockInitialContext, "mic should be an instance of MockInitialContext");
    }

    @Test
    void namingExceptionWithNullSystemErrThrowsNPE() {
        PrintStream originalErr = System.err;
        try {
            // force NPE inside e.printStackTrace()
            System.setErr(null);
            try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
                throw new NamingException("forced");
            })) {
                NullPointerException npe = assertThrows(NullPointerException.class, MockInitialContextFactory::initialize, "When System.err is null, a NullPointerException should be thrown");
                assertNull(MockInitialContextFactory.mic, "mic should remain null after NPE in exception handling");
            }
        } finally {
            System.setErr(originalErr);
        }
    }
}