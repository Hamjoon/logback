package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectMap_1_STest {

    @Test
    public void testGetObjectMap() {
        // Arrange – create a ModelInterpretationContext with minimal mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        BeanDescriptionCache beanCache = new BeanDescriptionCache();
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext, mockModel, beanCache, registry);

        // Act – put a couple of objects into the context
        mic.putObject("stringKey", "stringValue");
        mic.putObject("intKey", Integer.valueOf(42));

        // Retrieve the internal map
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert – the map contains exactly the objects we added
        assertEquals("Map should contain exactly two entries", 2, objectMap.size());
        assertEquals("stringValue", objectMap.get("stringKey"));
        assertEquals(Integer.valueOf(42), objectMap.get("intKey"));
    }
}
