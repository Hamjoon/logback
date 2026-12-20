package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_setEvaluator_Test {

    private EvaluatorFilter<Object> filter;

    @Mock
    private EventEvaluator<Object> mockEvaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        filter = new EvaluatorFilter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        filter = null;
    }

    /**
     * Supplies the test arguments for {@link #setEvaluator_behaviour(EventEvaluator, String)}.
     *
     * <ul>
     *   <li>Non‑null case – uses the {@code @Mock} {@code mockEvaluator}.</li>
     *   <li>Null case – passes {@code null} directly.</li>
     * </ul>
     *
     * @return a stream of arguments (evaluator, description)
     */
    private static Stream<Arguments> provideEvaluators() {
        // The mock instance is created by MockitoExtension and injected into the test class.
        // To make it available here, we retrieve it via a static helper method that will be
        // called after the test instance is constructed.
        return Stream.of(Arguments.of(getMockEvaluator(), "a non‑null MockEventEvaluator"), Arguments.of(null, "null"));
    }

    /**
     * Helper that obtains the {@code mockEvaluator} field from the currently running test instance.
     *
     * <p>JUnit creates a new test instance for each parameterized invocation, so the field
     * will be populated by Mockito before this method is called.</p>
     *
     * @return the injected mock {@link EventEvaluator}
     */
    private static EventEvaluator<Object> getMockEvaluator() {
        // This method will be called after the test class has been instantiated,
        // therefore we can safely retrieve the mock from a newly created instance.
        // Using reflection avoids a direct dependency on the test instance.
        try {
            // Create a temporary test instance to access the @Mock field
            EvaluatorFilter_setEvaluator_Test temp = new EvaluatorFilter_setEvaluator_Test();
            // Initialise Mockito annotations manually (the extension would normally do this)
            org.mockito.MockitoAnnotations.openMocks(temp).close();
            java.lang.reflect.Field field = EvaluatorFilter_setEvaluator_Test.class.getDeclaredField("mockEvaluator");
            field.setAccessible(true);
            return (EventEvaluator<Object>) field.get(temp);
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve mock evaluator for parameterized test", e);
        }
    }

    @Test
    void setEvaluator_assignsEvaluatorCorrectly() {
        // Given: a fresh EvaluatorFilter (created in @BeforeEach) and a mock evaluator
        // When: we set the evaluator
        filter.setEvaluator(mockEvaluator);
        // Then: getEvaluator should return the same instance that was set
        assertSame(mockEvaluator, filter.getEvaluator(), "EvaluatorFilter#getEvaluator should return the evaluator that was set via setEvaluator");
    }

    @Test
    void getEvaluator_returnsNullWhenNotSet() {
        // Given: a fresh EvaluatorFilter with no evaluator configured
        // When: we query the evaluator
        EventEvaluator<Object> evaluator = filter.getEvaluator();
        // Then: it should be null
        assertNull(evaluator, "EvaluatorFilter#getEvaluator should return null when no evaluator has been set");
    }

    /**
     * Parameterized test that covers both the non‑null and null evaluator scenarios.
     *
     * @param evaluator the evaluator to set (may be {@code null})
     * @param description a short description for the test case (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] setEvaluator with {1}")
    @MethodSource("provideEvaluators")
    void setEvaluator_behaviour(EventEvaluator<Object> evaluator, String description) {
        // When: the evaluator is set on the filter
        filter.setEvaluator(evaluator);
        // Then: getEvaluator must return exactly the same reference that was supplied
        assertSame(evaluator, filter.getEvaluator(), () -> "EvaluatorFilter#getEvaluator should return the same instance that was set via setEvaluator (" + description + ")");
    }
}