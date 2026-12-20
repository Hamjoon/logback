package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getBeanDescriptionCache()}.
 */
public class ModelInterpretationContext_getBeanDescriptionCache_17_STest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange – create a ModelInterpretationContext with mocked collaborators.
        Model mockModel = Mockito.mock(Model.class);
        VariableSubstitutionsHelper mockVsh = Mockito.mock(VariableSubstitutionsHelper.class);
        JoranConfiguratorBase mockConfigurator = Mockito.mock(JoranConfiguratorBase.class);
        Context mockContext = Mockito.mock(Context.class);

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockModel,
                mockVsh,
                mockConfigurator,
                mockContext
        );

        // Act – retrieve the cache twice.
        BeanDescriptionCache cacheFirst = mic.getBeanDescriptionCache();
        BeanDescriptionCache cacheSecond = mic.getBeanDescriptionCache();

        // Assert – the cache is non‑null, of the correct type, and the same instance is returned each time.
        assertNotNull("BeanDescriptionCache should not be null", cacheFirst);
        assertThat("Returned object should be a BeanDescriptionCache",
                cacheFirst, Matchers.instanceOf(BeanDescriptionCache.class));
        assertSame("Subsequent calls should return the same BeanDescriptionCache instance",
                cacheFirst, cacheSecond);
    }
}
