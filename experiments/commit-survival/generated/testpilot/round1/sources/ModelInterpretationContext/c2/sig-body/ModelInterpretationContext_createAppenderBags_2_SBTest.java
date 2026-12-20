package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ModelInterpretationContext_createAppenderBags_2_SBTest {

    @Test
    public void testCreateAppenderBags() {
        // Mock the collaborators required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Create the instance under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanDescriptionCache,
                mockRegistry
        );

        // Pre‑condition: the object map should be empty
        assertTrue("objectMap should be empty before creation", mic.objectMap.isEmpty());

        // Invoke the method under test
        mic.createAppenderBags();

        // Verify that the two expected keys are present
        assertThat(mic.objectMap, hasKey(JoranConstants.APPENDER_BAG));
        assertThat(mic.objectMap, hasKey(JoranConstants.APPENDER_REF_BAG));

        // Verify the values are maps and are initially empty
        Object appenderBag = mic.objectMap.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = mic.objectMap.get(JoranConstants.APPENDER_REF_BAG);

        assertThat(appenderBag, instanceOf(Map.class));
        assertThat(appenderRefBag, instanceOf(Map.class));

        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderMap = (Map<String, Appender<?>>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> appenderRefMap = (Map<String, AppenderAttachable<?>>) appenderRefBag;

        assertTrue("Appender bag map should be empty after creation", appenderMap.isEmpty());
        assertTrue("Appender ref bag map should be empty after creation", appenderRefMap.isEmpty());
    }
}
