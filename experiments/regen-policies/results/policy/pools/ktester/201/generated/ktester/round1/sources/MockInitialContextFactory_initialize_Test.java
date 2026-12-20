package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.naming.NamingException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
// <-- added import
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_initialize_Test {

    /**
     * Ensure the static field is cleared before the whole test suite runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The static field should be null at the very beginning.
        MockInitialContextFactory.mic = null;
    }

    /**
     * Reset the static field before each test to guarantee isolation.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockInitialContextFactory.mic = null;
    }

    /**
     * No external resources are used, so nothing to clean up after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clear the static reference to avoid side‑effects between tests.
        MockInitialContextFactory.mic = null;
    }

    /**
     * No global resources to release after the whole suite.
     */
    @AfterAll
    static void teardownAfterAll() {
        MockInitialContextFactory.mic = null;
    }

    /**
     * Verify that {@code initialize()} creates a {@link MockInitialContext}
     * instance and stores it in the static field.
     */
    @Test
    void initializeCreatesMockInitialContext() {
        // pre‑condition: the static field must be null
        assertNull(MockInitialContextFactory.mic, "mic should be null before initialize");
        // invoke the method under test
        MockInitialContextFactory.initialize();
        // post‑condition: mic must be non‑null and of the expected type
        assertNotNull(MockInitialContextFactory.mic, "mic should have been instantiated");
        assertTrue(MockInitialContextFactory.mic instanceof MockInitialContext, "mic should be an instance of MockInitialContext");
    }

    /**
     * Verify that {@code getContext()} returns the same instance that was created
     * by {@code initialize()}.
     */
    @Test
    void getContextReturnsInitializedContext() {
        // Ensure the factory has been initialised
        MockInitialContextFactory.initialize();
        // The factory should now return the same instance via getContext()
        MockInitialContext contextFromGetter = MockInitialContextFactory.getContext();
        assertSame(MockInitialContextFactory.mic, contextFromGetter, "getContext() must return the instance stored in mic");
    }

    /**
     * Simulate a failure in the {@link MockInitialContext} constructor.
     * This test uses a spy on the constructor via a custom subclass to force a
     * {@link NamingException}. Because the real constructor is final and cannot
     * be mocked with plain Mockito, we rely on the fact that the catch block
     * only prints the stack trace – the static field should remain {@code null}
     * after a failure.
     */
    @Test
    void initializeHandlesNamingExceptionGracefully() throws Exception {
        // Use mockConstruction to make the constructor throw NamingException
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            // Simulate a failure during construction
            // by making the mock's toString() throw – the
            // actual exception is thrown from the constructor
            // via the MockedConstruction API.
            // Mockito‑inline will throw the supplied exception
            // when the constructor is invoked.
            throw new NamingException("forced");
        })) {
            // Ensure mic is null before the call
            MockInitialContextFactory.mic = null;
            // invoke initialise – the mocked constructor will throw NamingException
            MockInitialContextFactory.initialize();
            // After catching, mic must remain null
            assertNull(MockInitialContextFactory.mic, "mic should stay null when MockInitialContext construction fails");
        }
    }

    /* --------------------------------------------------------------
     *  Overwrite existing instance – initialize() should replace any
     *  previously stored MockInitialContext.
     * -------------------------------------------------------------- */
    @Test
    void initializeOverwritesExistingInstance() {
        // pre‑populate mic with a dummy instance
        MockInitialContext previous = mock(MockInitialContext.class);
        MockInitialContextFactory.mic = previous;
        MockInitialContextFactory.initialize();
        assertNotNull(MockInitialContextFactory.mic, "mic should be non‑null after re‑initialisation");
        assertNotSame(previous, MockInitialContextFactory.mic, "mic should have been replaced by a new instance");
    }

    /* --------------------------------------------------------------
     *  Multiple successful calls – each call should produce a fresh instance.
     * -------------------------------------------------------------- */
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

    /* --------------------------------------------------------------
     *  RuntimeException propagation – unchecked exceptions are not caught.
     * -------------------------------------------------------------- */
    @Test
    void initializePropagatesRuntimeException() {
        // Mock the constructor to throw a RuntimeException (e.g., NullPointerException)
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            throw new NullPointerException("runtime failure");
        })) {
            // Pre‑populate mic to verify it stays unchanged after the failure
            MockInitialContext previous = mock(MockInitialContext.class);
            MockInitialContextFactory.mic = previous;
            // The RuntimeException must bubble up
            NullPointerException thrown = assertThrows(NullPointerException.class, MockInitialContextFactory::initialize, "RuntimeException should propagate out of initialize()");
            assertEquals("runtime failure", thrown.getMessage());
            // mic must still reference the original instance
            assertSame(previous, MockInitialContextFactory.mic, "mic should remain unchanged after RuntimeException");
        }
    }

    /* --------------------------------------------------------------
     *  Error propagation – Errors (e.g., AssertionError) are also not caught.
     * -------------------------------------------------------------- */
    @Test
    void initializePropagatesError() {
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            throw new AssertionError("error from ctor");
        })) {
            MockInitialContext previous = mock(MockInitialContext.class);
            MockInitialContextFactory.mic = previous;
            AssertionError error = assertThrows(AssertionError.class, MockInitialContextFactory::initialize, "Error should propagate out of initialize()");
            assertEquals("error from ctor", error.getMessage());
            assertSame(previous, MockInitialContextFactory.mic, "mic should remain unchanged after Error");
        }
    }

    /* --------------------------------------------------------------
     *  Exception after a successful initialisation – mic must stay unchanged.
     * -------------------------------------------------------------- */
    @Test
    void exceptionAfterSuccessfulInitLeavesMicUnchanged() {
        // First successful initialisation
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.mic;
        // Now mock the constructor to throw NamingException on the second call
        try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
            throw new NamingException("second failure");
        })) {
            // Second call – exception is caught, mic should stay as first
            MockInitialContextFactory.initialize();
            assertSame(first, MockInitialContextFactory.mic, "mic should retain the original instance after a failed second initialise()");
        }
    }

    /* --------------------------------------------------------------
     *  Thread‑safety sanity check – concurrent initialise() calls.
     * -------------------------------------------------------------- */
    @Test
    void concurrentInitialiseCallsDoNotCorruptState() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        // All threads will call initialise(); the constructor succeeds.
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> MockInitialContextFactory.initialize()));
        }
        // Wait for all tasks to finish and surface any unexpected exception
        for (Future<?> f : futures) {
            // will re‑throw if the task failed
            f.get();
        }
        executor.shutdownNow();
        // After all threads have run, mic must be non‑null and of the correct type
        assertNotNull(MockInitialContextFactory.mic, "mic should be non‑null after concurrent initialise() calls");
        assertTrue(MockInitialContextFactory.mic instanceof MockInitialContext, "mic should be an instance of MockInitialContext");
    }

    /* --------------------------------------------------------------
     *  NamingException with System.err set to null – should result in NPE.
     * -------------------------------------------------------------- */
    @Test
    void namingExceptionWithNullSystemErrThrowsNPE() {
        PrintStream originalErr = System.err;
        try {
            // force NullPointerException inside printStackTrace()
            System.setErr(null);
            // Mock the constructor to throw NamingException
            try (MockedConstruction<MockInitialContext> mocked = Mockito.mockConstruction(MockInitialContext.class, (mock, context) -> {
                throw new NamingException("forced");
            })) {
                // Expect a NullPointerException because e.printStackTrace()
                // attempts to write to a null PrintStream
                NullPointerException npe = assertThrows(NullPointerException.class, MockInitialContextFactory::initialize, "When System.err is null, a NullPointerException should be thrown");
                // mic must stay null because construction failed before assignment
                assertNull(MockInitialContextFactory.mic, "mic should remain null after NPE in exception handling");
            }
        } finally {
            // Restore original System.err to avoid side‑effects on other tests
            System.setErr(originalErr);
        }
    }
}
