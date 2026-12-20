package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObjectMap()}.
 */
public class ModelInterpretationContext_getObjectMap_1_SBTest {

    @Test
    public void testGetObjectMap() {
        // Arrange: create a ModelInterpretationContext with mocked collaborators.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The available constructors are:
        //   ModelInterpretationContext(Context)
        //   ModelInterpretationContext(Context, Object)
        //   ModelInterpretationContext(ModelInterpretationContext)
        // The second one accepts a generic Object – we can pass the mocked Model.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: retrieve the object map.
        Map<String, Object> objectMap = mic.getObjectMap();

        // Assert: the map is non‑null and initially empty.
        assertNotNull("Object map should not be null", objectMap);
        assertTrue("Object map should be empty initially", objectMap.isEmpty());

        // Act: put a value into the map.
        String testKey = "testKey";
        Object testValue = new Object();
        objectMap.put(testKey, testValue);

        // Assert: the same map instance is returned on subsequent calls.
        assertSame("Subsequent calls should return the same map instance",
                objectMap, mic.getObjectMap());

        // Assert: the value can be retrieved correctly.
        assertThat("Map should contain the inserted key",
                mic.getObjectMap(), hasKey(testKey));
        assertSame("Retrieved value should be the same as the inserted one",
                testValue, mic.getObjectMap().get(testKey));
    }
}
