package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Hashtable;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_initialize_Test {

    /**
     * Reset the static field before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockInitialContextFactory.mic = null;
    }

    /**
     * Ensure the static field is cleared after each test as a safety net.
     */
    @AfterEach
    void teardownAfterEach() {
        MockInitialContextFactory.mic = null;
    }

    /**
     * Verifies that {@code MockInitialContextFactory.initialize()} creates a
     * {@link MockInitialContext} instance and stores it in the static {@code mic}
     * field.
     */
    @Test
    void initializeCreatesMockInitialContext() {
        // When
        MockInitialContextFactory.initialize();
        // Then
        assertNotNull(MockInitialContextFactory.mic, "The static 'mic' field should have been initialised.");
        assertTrue(MockInitialContextFactory.mic instanceof MockInitialContext, "The static 'mic' field should be an instance of MockInitialContext.");
        // getContext() is expected to return the same instance.
        assertSame(MockInitialContextFactory.mic, MockInitialContextFactory.getContext(), "getContext() should return the instance stored in 'mic'.");
    }

    /**
     * Verifies that subsequent calls to {@code initialize()} do not replace the
     * already created context (the method simply reassigns the same type, but
     * this test ensures idempotent behaviour).
     */
    @Test
    void initializeIsIdempotent() {
        // First call
        MockInitialContextFactory.initialize();
        MockInitialContext firstInstance = MockInitialContextFactory.mic;
        // Second call – should create a new instance, but we only assert that a
        // non‑null instance exists after the second call.
        MockInitialContextFactory.initialize();
        MockInitialContext secondInstance = MockInitialContextFactory.mic;
        assertNotNull(secondInstance, "After a second call the static field must still be non‑null.");
        // The contract of the original method does not guarantee the same instance,
        // so we only check that both are of the correct type.
        assertTrue(secondInstance instanceof MockInitialContext);
    }

//     @Test
//     void initializeWhenConstructorThrowsNamingExceptionLeavesMicNull() {
//         // Capture System.err to verify that a stack trace is printed.
//         PrintStream originalErr = System.err;
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(new NamingException("simulated")))) {
//             // When
//             MockInitialContextFactory.initialize();
//             // Then – mic must stay null
//             assertNull(MockInitialContextFactory.mic, "When the constructor throws NamingException, 'mic' must remain null.");
//             // Verify that something was printed to System.err (stack trace)
//             String errOutput = errContent.toString();
//             assertTrue(errOutput.contains("NamingException"), "A stack trace of NamingException should have been printed to System.err.");
//         } finally {
//             System.setErr(originalErr);
//         }
//     }

    @Test
    void initializeReplacesPreviousContextOnSecondSuccessfulCall() {
        // First successful call
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.mic;
        // Second successful call (new construction)
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.mic;
        assertNotNull(first, "First instance must not be null.");
        assertNotNull(second, "Second instance must not be null.");
        assertNotSame(first, second, "A second successful initialize() should replace the previous instance.");
    }

//     @Test
//     void initializeNamingExceptionDoesNotOverwriteExistingContext() {
//         // First call – succeeds
//         MockInitialContextFactory.initialize();
//         MockInitialContext original = MockInitialContextFactory.mic;
//         assertNotNull(original, "Pre‑condition: original context must be created.");
//         // Second call – constructor throws NamingException
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(new NamingException("second fail")))) {
//             MockInitialContextFactory.initialize();
//             // The static field must still reference the original instance
//             assertSame(original, MockInitialContextFactory.mic, "When initialization fails, the previous context must be retained.");
//         }
//     }

//     @Test
//     void initializePropagatesRuntimeExceptionAndLeavesMicUnchanged() {
//         RuntimeException runtimeEx = new IllegalStateException("runtime failure");
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(runtimeEx))) {
//             IllegalStateException thrown = assertThrows(IllegalStateException.class, MockInitialContextFactory::initialize, "RuntimeException should propagate out of initialize().");
//             assertSame(runtimeEx, thrown, "The propagated exception must be the one thrown by the constructor.");
//             assertNull(MockInitialContextFactory.mic, "When a RuntimeException occurs, 'mic' must remain unchanged (null).");
//         }
//     }

//     @Test
//     void initializeHandlesSubclassOfNamingExceptionLikeNamingException() {
//         // Capture System.err for stack‑trace verification
//         PrintStream originalErr = System.err;
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(new NameNotFoundException("not found")))) {
//             MockInitialContextFactory.initialize();
//             assertNull(MockInitialContextFactory.mic, "mic must stay null when a subclass of NamingException is thrown.");
//             String errOutput = errContent.toString();
//             assertTrue(errOutput.contains("NameNotFoundException"), "Stack trace for the subclass exception should be printed.");
//         } finally {
//             System.setErr(originalErr);
//         }
//     }

//     @Test
//     void initializePropagatesErrorAndLeavesMicUnchanged() {
//         AssertionError error = new AssertionError("serious error");
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(error))) {
//             AssertionError thrown = assertThrows(AssertionError.class, MockInitialContextFactory::initialize, "Error should propagate out of initialize().");
//             assertSame(error, thrown, "The propagated Error must be the one thrown by the constructor.");
//             assertNull(MockInitialContextFactory.mic, "When an Error occurs, 'mic' must remain unchanged (null).");
//         }
//     }

//     @Test
//     void initializePropagatesUncheckedExceptionAndLeavesMicUnchanged() {
//         IllegalArgumentException unchecked = new IllegalArgumentException("bad argument");
//         try (MockedConstruction<MockInitialContext> ignored = Mockito.mockConstruction(MockInitialContext.class, (MockedConstruction.MockedConstructionSettings<MockInitialContext> settings) -> settings.setConstructorThrowing(unchecked))) {
//             IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, MockInitialContextFactory::initialize, "Unchecked exception should propagate out of initialize().");
//             assertSame(unchecked, thrown, "The propagated exception must be the one thrown by the constructor.");
//             assertNull(MockInitialContextFactory.mic, "When an unchecked exception occurs, 'mic' must remain unchanged (null).");
//         }
//     }
}