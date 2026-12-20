package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectMap_1_STest {

    @Test
    public void testGetObjectMap() {
        // Arrange – create a ModelInterpretationContext with mocked collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanDescriptionCache,
                mockRegistry
        );

        // Act – obtain the object map for the first time
        Map<String, Object> mapFirst = mic.getObjectMap();

        // Assert – the map should be non‑null and initially empty
        assertNotNull("Object map should not be null", mapFirst);
        assertTrue("Object map should be empty initially", mapFirst.isEmpty());

        // Act – modify the map
        mapFirst.put("testKey", "testValue");

        // Obtain the map again
        Map<String, Object> mapSecond = mic.getObjectMap();

        // Assert – both references should be the same instance and contain the entry we added
        assertSame("Subsequent calls should return the same map instance", mapFirst, mapSecond);
        assertEquals("Map should contain the value we put earlier", "testValue", mapSecond.get("testKey"));
    }
}
