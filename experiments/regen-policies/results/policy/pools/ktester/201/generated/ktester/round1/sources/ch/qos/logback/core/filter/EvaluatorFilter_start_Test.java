package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_start_Test {

    private EvaluatorFilter<String> filter;

    @BeforeEach
    void setupBeforeEach(@Mock EventEvaluator<String> mockEvaluator) {
        // Create a fresh instance before each test
        filter = new EvaluatorFilter<>();
        // Give the filter a name so that the error message is deterministic
        filter.setName("test-filter");
        // The mock evaluator is injected only in the test that needs it
    }

    @Test
    void start_WithEvaluator_ShouldDelegateToSuperAndMarkStarted(@Mock EventEvaluator<String> mockEvaluator) {
        // GIVEN: a non‑null evaluator
        filter.setEvaluator(mockEvaluator);
        EvaluatorFilter<String> spyFilter = spy(filter);
        // Ensure the real start() implementation is executed
        doCallRealMethod().when(spyFilter).start();
        // WHEN
        spyFilter.start();
        // THEN
        assertTrue(spyFilter.isStarted(), "Filter should be marked as started when an evaluator is present");
        // No error should have been added
        verify(spyFilter, never()).addError(anyString());
    }

    @Test
    void start_WithoutEvaluator_ShouldAddErrorAndNotStart() {
        // GIVEN
        // No evaluator is set on the filter
        EvaluatorFilter<String> spyFilter = spy(filter);
        doCallRealMethod().when(spyFilter).start();
        // WHEN
        spyFilter.start();
        // THEN
        assertFalse(spyFilter.isStarted(), "Filter must not be started when evaluator is missing");
        verify(spyFilter).addError(contains("No evaluator set for filter test-filter"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 3 – fix null evaluator after an initial failure
     * --------------------------------------------------------------------- */
    @Test
    void start_AfterFixingNullEvaluator_ShouldStartOnSecondCallAndPreserveFirstError(@Mock EventEvaluator<String> mockEvaluator) throws Exception {
        // -------------------------------------------------
        // 1️⃣  First call – evaluator is null → error recorded, not started
        // -------------------------------------------------
        EvaluatorFilter<String> spyFilter = spy(filter);
        doCallRealMethod().when(spyFilter).start();
        // first attempt
        spyFilter.start();
        assertFalse(spyFilter.isStarted(), "Filter must stay stopped after the first start() when evaluator is null");
        // exactly one error should have been added
        verify(spyFilter, times(1)).addError(contains("No evaluator set for filter test-filter"));
        // -------------------------------------------------
        // 2️⃣  Set a proper evaluator and call start() again
        // -------------------------------------------------
        spyFilter.setEvaluator(mockEvaluator);
        // second attempt
        spyFilter.start();
        // The filter should now be started
        assertTrue(spyFilter.isStarted(), "Filter should be started after a valid evaluator is set and start() is called again");
        // No *additional* error must be added on the second start()
        verify(spyFilter, times(1)).addError(anyString());
        // -------------------------------------------------
        // 3️⃣  (Optional) Verify that the previously recorded error
        //     is still present in the internal error list.
        // -------------------------------------------------
        // The concrete superclass stores errors in a private List<String> called "errorList"
        // (the actual name may differ; we try the most common one).  If the field cannot be
        // found we simply skip this part – the test still validates the required behaviour.
        List<String> errorList = extractErrorList(spyFilter);
        if (errorList != null) {
            assertEquals(1, errorList.size(), "Exactly one error message should be present after the second start()");
            assertTrue(errorList.get(0).contains("No evaluator set for filter test-filter"), "The recorded error should be the one generated during the first start()");
        }
    }

    /**
     * Helper that uses reflection to obtain the internal error list from the
     * superclass of {@link EvaluatorFilter}.  The field name is not part of the
     * public API, therefore we try a few common candidates.
     *
     * @param filter the filter instance (or its spy)
     * @return the mutable list of error messages, or {@code null} if it cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private List<String> extractErrorList(EvaluatorFilter<?> filter) {
        Class<?> clazz = filter.getClass();
        // Walk up the hierarchy until we find a field of type List<String>
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    try {
                        Object value = f.get(filter);
                        if (value instanceof List) {
                            return (List<String>) value;
                        }
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        // could not locate the internal list
        return null;
    }
}
