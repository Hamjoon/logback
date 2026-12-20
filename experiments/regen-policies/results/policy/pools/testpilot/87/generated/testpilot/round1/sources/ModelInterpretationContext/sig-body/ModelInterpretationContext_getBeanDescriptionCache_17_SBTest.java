package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create mocks for the dependencies required by ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        VariableSubstitutionsHelper mockHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // Act: instantiate the class under test and retrieve the cache
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel, mockHelper);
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
