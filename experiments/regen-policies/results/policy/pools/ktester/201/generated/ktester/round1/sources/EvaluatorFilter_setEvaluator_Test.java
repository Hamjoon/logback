package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.boolex.EvaluationException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import ch.qos.logback.core.boolex.EventEvaluatorBase;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_setEvaluator_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private EvaluatorFilter<Object> filter;

    /**
     * A mock {@link EventEvaluator} used to verify assignment.
     */
    @Mock
    private EventEvaluator<Object> mockEvaluator;

    /**
     * A minimal concrete implementation of {@link EventEvaluator} used for
     * verification that subclass instances are handled correctly.
     */
    private static class CustomEventEvaluator<E> extends EventEvaluatorBase<E> {

        @Override
        public boolean evaluate(E event) throws EvaluationException {
            // Simple deterministic implementation – not used by the tests.
            return true;
        }
    }

    /**
     * A simple mock implementation of {@link EventEvaluator} used when we need
     * a real (non‑mockito) instance. It always returns {@code false}.
     */
    private static class MockEventEvaluator<E> extends EventEvaluatorBase<E> {

        @Override
        public boolean evaluate(E event) throws EvaluationException {
            return false;
        }
    }

    /**
     * Runs before each test – creates a new filter instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        filter = new EvaluatorFilter<>();
    }

    /**
     * Runs after each test – clears the reference to help GC.
     */
    @AfterEach
    void teardownAfterEach() {
        filter = null;
    }

    /**
     * Verify that {@code setEvaluator} stores the supplied evaluator.
     */
    @Test
    void setEvaluator_assignsEvaluator_correctly() {
        // GIVEN – a fresh EvaluatorFilter (already created in @BeforeEach)
        // and a mocked EventEvaluator (injected by Mockito).
        // WHEN
        filter.setEvaluator(mockEvaluator);
        // THEN
        assertSame(mockEvaluator, filter.getEvaluator(), "The evaluator returned by getEvaluator() should be the same instance set via setEvaluator()");
    }

    /**
     * Verify that setting a {@code null} evaluator is tolerated and reflected by the getter.
     */
    @Test
    void setEvaluator_allowsNullEvaluator() {
        // GIVEN
        // (filter already instantiated)
        // WHEN
        filter.setEvaluator(null);
        // THEN
        assertNull(filter.getEvaluator(), "When a null evaluator is set, getEvaluator() should return null");
    }

    /**
     * Verify that a second call to {@code setEvaluator} replaces the previously stored evaluator.
     */
    @Test
    void setEvaluator_replacesPreviousEvaluator() {
        // GIVEN
        EventEvaluator<Object> first = mockEvaluator;
        EventEvaluator<Object> second = new MockEventEvaluator<>();
        // WHEN
        filter.setEvaluator(first);
        filter.setEvaluator(second);
        // THEN
        assertSame(second, filter.getEvaluator(), "The getter should return the most recent evaluator after replacement");
    }

    /**
     * Ensure that a previously set non‑null evaluator can be cleared by a subsequent {@code null} call.
     */
    @Test
    void setEvaluator_nullAfterNonNull_clearsEvaluator() {
        // GIVEN
        filter.setEvaluator(mockEvaluator);
        // WHEN
        filter.setEvaluator(null);
        // THEN
        assertNull(filter.getEvaluator(), "After setting null, the internal evaluator reference should be cleared");
    }

    /**
     * Confirm that a concrete subclass of {@link EventEvaluator} is accepted unchanged.
     */
    @Test
    void setEvaluator_acceptsSubclassImplementation() {
        // GIVEN
        CustomEventEvaluator<Object> custom = new CustomEventEvaluator<>();
        // WHEN
        filter.setEvaluator(custom);
        // THEN
        assertSame(custom, filter.getEvaluator(), "A subclass of EventEvaluator should be stored and returned unchanged");
    }

    /**
     * Validate that setting the same evaluator instance twice does not alter the stored reference.
     */
    @Test
    void setEvaluator_idempotentCall_returnsSameInstance() {
        // GIVEN
        EventEvaluator<Object> evaluator = mockEvaluator;
        // WHEN
        filter.setEvaluator(evaluator);
        // second call with the same reference
        filter.setEvaluator(evaluator);
        // THEN
        assertSame(evaluator, filter.getEvaluator(), "Repeatedly setting the same instance should keep the original reference");
    }

    /**
     * Check that a dynamic proxy implementing {@link EventEvaluator} is stored verbatim.
     */
    @Test
    void setEvaluator_acceptsDynamicProxy() {
        // GIVEN: create a proxy that implements EventEvaluator<Object>
        InvocationHandler handler = (proxy, method, args) -> {
            // For the purpose of this test we don't need real evaluation logic.
            // Return a default value for boolean methods, otherwise null.
            if (method.getReturnType() == boolean.class) {
                return false;
            }
            return null;
        };
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> proxyEvaluator = (EventEvaluator<Object>) Proxy.newProxyInstance(EvaluatorFilter_setEvaluator_Test.class.getClassLoader(), new Class[] { EventEvaluator.class }, handler);
        // WHEN
        filter.setEvaluator(proxyEvaluator);
        // THEN
        assertSame(proxyEvaluator, filter.getEvaluator(), "The proxy instance should be stored and returned without modification");
    }
}
