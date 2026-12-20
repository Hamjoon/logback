package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link ModelInterpretationContext#getBeanDescriptionCache()}.
 */
public class ModelInterpretationContext_getBeanDescriptionCache_17_STest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create a mock Context and a mock Model – the concrete
        // implementations are not needed for this test.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the ModelInterpretationContext and retrieve the cache.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        BeanDescriptionCache cacheFirstCall = mic.getBeanDescriptionCache();

        // Assert: the cache must be non‑null and of the expected type.
        assertNotNull("BeanDescriptionCache should not be null", cacheFirstCall);
        assertThat("Returned object should be a BeanDescriptionCache",
                cacheFirstCall, Matchers.instanceOf(BeanDescriptionCache.class));

        // Act again: retrieve the cache a second time.
        BeanDescriptionCache cacheSecondCall = mic.getBeanDescriptionCache();

        // Assert: both calls must return the same instance (caching behavior).
        assertSame("Subsequent calls should return the same BeanDescriptionCache instance",
                cacheFirstCall, cacheSecondCall);
    }
}
