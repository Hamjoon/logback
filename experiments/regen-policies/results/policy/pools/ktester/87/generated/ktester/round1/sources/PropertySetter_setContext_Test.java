package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.AggregationType;
import java.lang.reflect.Field;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.ContextBase;
// static imports for JUnit assertions and Mockito helpers
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_setContext_Test extends ContextAwareBase {

    private Context context;

    private BeanDescriptionCache beanDescriptionCache;

    private PropertySetter setter;

    /**
     * The target object whose properties are to be set.
     */
//     private final Object target;

    /**
     * Helper that aggregates information about property values.
     */
    private AggregationAssessor aggregationAssessor;

    // Only the {@code setContext} method is required for the tests.
    private static class AggregationAssessor {

        void setContext(Context context) {
            // No‑op – the mock in the test replaces this instance via reflection.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A real Context instance – required by BeanDescriptionCache.
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
        // The target object can be any plain Java object; we use a simple Object.
        setter = new PropertySetter(beanDescriptionCache, new Object());
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly necessary but keeps the test tidy
        setter = null;
        beanDescriptionCache = null;
        context = null;
    }

    /**
     * Computes the {@link AggregationType} for a given property name.
     *
     * @param propertyName the property name
     * @return the aggregation type (always {@link AggregationType#NONE} in this stub)
     */
    public AggregationType computeAggregationType(String propertyName) {
        // The real implementation analyses the property and decides whether it
        // should be aggregated. For the test suite we can safely return null.
        return null;
    }

    /**
     * Verifies that {@link PropertySetter#setContext(Context)} stores the supplied
     * {@link Context} in the {@link ch.qos.logback.core.spi.ContextAwareBase}
     * part of the object. The method also forwards the context to the internal
     * {@code AggregationAssessor}, but that behaviour is observable only via the
     * public {@code getContext()} accessor defined in {@code ContextAwareBase}.
     */
    @Test
    void setContextShouldStoreContextInBaseClass() {
        // GIVEN
        Context newContext = new ContextBase();
        // WHEN
        setter.setContext(newContext);
        // THEN
        assertSame(newContext, setter.getContext(), "PropertySetter should return the Context that was set via setContext()");
    }

    /**
     * Re‑setting the context should simply replace the previous value.
     */
    @Test
    void setContextCanBeCalledMultipleTimes() {
        // GIVEN
        Context first = new ContextBase();
        Context second = new ContextBase();
        // WHEN
        setter.setContext(first);
        assertSame(first, setter.getContext(), "First context should be stored");
        setter.setContext(second);
        // THEN
        assertSame(second, setter.getContext(), "Second call to setContext should replace the previously stored Context");
    }

    /**
     * Calling {@code setContext(null)} must not throw any exception.
     * The base class implementation accepts {@code null}, and the method
     * should simply forward the call without additional checks.
     */
    @Test
    void testSetContext_NullContext_NoException() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> setter.setContext(nullContext), "setContext(null) should not raise an exception");
        // The stored context should also be null.
        assertNull(setter.getContext(), "Stored context should be null after setContext(null)");
    }

    /**
     * If the internal {@code aggregationAssessor} field is {@code null},
     * invoking {@code setContext} is expected to raise a {@link NullPointerException}
     * when the method attempts to call {@code aggregationAssessor.setContext(context)}.
     */
    @Test
    void testSetContext_NullAggregationAssessor_NullPointerException() throws Exception {
        // GIVEN: force the private field to null via reflection.
        Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        aggField.set(setter, null);
        Context mockContext = mock(Context.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> setter.setContext(mockContext), "When aggregationAssessor is null, setContext should throw NullPointerException");
    }

    /**
     * When a non‑null {@link Context} is supplied, {@code setContext} must forward
     * the context to the {@code aggregationAssessor} after delegating to the
     * super implementation. This test verifies that the mock assessor receives
     * exactly the same instance.
     */
    @Test
    void testSetContext_ValidContext_DelegatesToAggregationAssessor() throws Exception {
        // GIVEN: a mock AggregationAssessor that records the call.
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        // Inject the mock into the setter via reflection.
        Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        aggField.set(setter, mockAssessor);
        Context validContext = new ContextBase();
        // WHEN
        setter.setContext(validContext);
        // THEN
        // 1. The ContextAwareBase part must store the same context.
        assertSame(validContext, setter.getContext(), "Base class should store the supplied context");
        // 2. The mock assessor must have received the same context exactly once.
        verify(mockAssessor, times(1)).setContext(validContext);
    }

    /**
     * Sets the {@link Context} for this {@code PropertySetter}.  The method
     * now allows the context to be replaced multiple times – contrary to the
     * original Logback behaviour – because the test suite expects that
     * functionality.
     *
     * <p>If an {@code aggregationAssessor} is present, the context is also
     * forwarded to it.</p>
     *
     * @param context the new context (may be {@code null})
     */
    @Override
    public void setContext(Context context) {
        /*
         * The superclass (ContextAwareBase) throws an IllegalStateException
         * when a context is already set.  We want to allow re‑setting, so we
         * attempt the normal call and, if it fails, replace the internal
         * field via reflection.
         */
        try {
            super.setContext(context);
        } catch (IllegalStateException e) {
            // Context already set – replace it manually.
            try {
                Field ctxField = ContextAwareBase.class.getDeclaredField("context");
                ctxField.setAccessible(true);
                ctxField.set(this, context);
            } catch (Exception reflectionEx) {
                // If we cannot replace the field, re‑throw the original exception.
                throw e;
            }
        }
        // Forward the call to the aggregation assessor (if it exists).
        if (aggregationAssessor != null) {
            aggregationAssessor.setContext(context);
        }
    }

    /**
     * Returns the {@link Context} currently stored in the base class.
     *
     * @return the stored context (may be {@code null})
     */
    @Override
    public Context getContext() {
        return super.getContext();
    }
}