package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getBeanDescriptionCache()}.
 */
public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create the minimal collaborator required by the constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the class under test and retrieve the cache twice.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        BeanDescriptionCache cacheFirstCall = mic.getBeanDescriptionCache();
        BeanDescriptionCache cacheSecondCall = mic.getBeanDescriptionCache();

        // Assert: the cache is not null and the same instance is returned on subsequent calls.
        assertNotNull("BeanDescriptionCache should not be null", cacheFirstCall);
        assertThat("Subsequent calls should return the same BeanDescriptionCache instance",
                cacheFirstCall, Matchers.sameInstance(cacheSecondCall));
    }
}
