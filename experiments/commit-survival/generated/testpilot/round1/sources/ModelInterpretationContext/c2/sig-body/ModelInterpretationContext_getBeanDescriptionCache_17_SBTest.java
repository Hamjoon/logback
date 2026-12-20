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
 * Tests for {@link ModelInterpretationContext#getBeanDescriptionCache()}.
 */
public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create the minimal collaborators required by the constructor.
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Act: instantiate the class under test and retrieve the cache twice.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockModel, mockContext, mockRegistry);
        BeanDescriptionCache cacheFirstCall = mic.getBeanDescriptionCache();
        BeanDescriptionCache cacheSecondCall = mic.getBeanDescriptionCache();

        // Assert: the cache is not null and the same instance is returned on subsequent calls.
        assertNotNull("BeanDescriptionCache should not be null", cacheFirstCall);
        assertThat("Subsequent calls should return the same BeanDescriptionCache instance",
                cacheFirstCall, Matchers.sameInstance(cacheSecondCall));
    }
}
