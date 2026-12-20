package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EvaluationException;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_start_Test {

    /**
     * Mocked evaluator used in the “evaluator present” scenario.
     */
    @Mock
    EventEvaluator<Object> mockEvaluator;

    /**
     * Instance under test – created as a spy so that we can verify protected calls.
     */
    EvaluatorFilter<Object> filterSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test to avoid cross‑test interference.
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        filterSpy = Mockito.spy(filter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to release any interactions recorded during a test.
        clearInvocations(filterSpy);
    }

    @Test
    void start_WithEvaluator_ShouldDelegateToSuperAndMarkStarted() {
        // GIVEN
        filterSpy.setEvaluator(mockEvaluator);
        // WHEN
        filterSpy.start();
        // THEN
        // The filter should be marked as started (the super.start() was executed).
        assertTrue(filterSpy.isStarted(), "Filter should be started when an evaluator is set");
        // No error should have been added.
        verify(filterSpy, never()).addError(anyString());
    }

    @Test
    void start_WithoutEvaluator_ShouldNotStartAndAddError() {
        // GIVEN
        // (evaluator is left as null – the default state)
        // WHEN
        filterSpy.start();
        // THEN
        // The filter must remain not started.
        assertFalse(filterSpy.isStarted(), "Filter must not be started when evaluator is missing");
        // An appropriate error message must be logged.
        verify(filterSpy, times(1)).addError(contains("No evaluator set for filter"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void start_WithNullNameAndNoEvaluator_ShouldAddErrorContainingNullName() {
        // GIVEN
        // Ensure the filter name is null – it is the default, but we set it
        // explicitly for clarity.
        // protected in AbstractComponent; spy can call it
        filterSpy.setName(null);
        // WHEN
        filterSpy.start();
        // THEN
        assertFalse(filterSpy.isStarted(), "Filter must not be started when evaluator is missing");
        // The error message must contain the literal "null" for the name.
        verify(filterSpy, times(1)).addError(contains("No evaluator set for filter null"));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void start_WithCustomEvaluatorImplementation_ShouldStart() {
//         // GIVEN
//         // A simple EventEvaluator that never throws and always returns false.
//         EventEvaluator<Object> customEvaluator = new EventEvaluator<Object>() {
// 
//             @Override
//             public boolean evaluate(Object event) throws EvaluationException {
//                 // No evaluation logic needed for the start() test.
//                 return false;
//             }
// 
//             @Override
//             public void start() {
//                 // No‑op – the filter does not rely on evaluator.start()
//             }
// 
//             @Override
//             public void stop() {
//                 // No‑op
//             }
// 
//             @Override
//             public boolean isStarted() {
//                 return true;
//             }
// 
//             // In this Logback version EventEvaluator is an abstract class that
//             // declares an abstract setName(String) method. We provide a no‑op
//             // implementation to satisfy the compiler.
//             @Override
//             public void setName(String name) {
//                 // No‑op for the test
//             }
// 
//             // The abstract getName() method also has to be implemented.
//             @Override
//             public String getName() {
//                 // Returning null is acceptable for the test scenario.
//                 return null;
//             }
//         };
//         filterSpy.setEvaluator(customEvaluator);
//         // WHEN
//         filterSpy.start();
//         // THEN
//         assertTrue(filterSpy.isStarted(), "Filter should be started when a non‑null custom evaluator is set");
//         verify(filterSpy, never()).addError(anyString());
//     }
}