package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link ModelInterpretationContext#getBeanDescriptionCache()}.
 *
 * The original test tried to use a non‑existent constructor
 * {@code ModelInterpretationContext(Context, Model, VariableSubstitutionsHelper)}.
 * The real class only provides the following constructors:
 *
 * <ul>
 *   <li>{@code ModelInterpretationContext(Context)}</li>
 *   <li>{@code ModelInterpretationContext(Context, Object)}</li>
 *   <li>{@code ModelInterpretationContext(ModelInterpretationContext)}</li>
 * </ul>
 *
 * The test now uses the {@code (Context, Object)} constructor, passing the mocked
 * {@link Model} as the second argument. The {@code VariableSubstitutionsHelper}
 * is not required for the {@code getBeanDescriptionCache()} method, so it has
 * been removed.
 */
public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create mocks for the dependencies required by ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the class under test using the constructor that actually exists
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        BeanDescriptionCache cacheFirstCall = mic.getBeanDescriptionCache();

        // Assert: the cache should be non‑null and of the correct type
        assertNotNull("BeanDescriptionCache should not be null", cacheFirstCall);
        assertThat("Returned object should be a BeanDescriptionCache", cacheFirstCall, instanceOf(BeanDescriptionCache.class));

        // Act again: ensure the same instance is returned on subsequent calls
        BeanDescriptionCache cacheSecondCall = mic.getBeanDescriptionCache();

        // Assert: both calls should return the identical cache instance
        assertSame("Subsequent calls should return the same BeanDescriptionCache instance", cacheFirstCall, cacheSecondCall);
    }
}
