package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_createAppenderBags_2_STest {

    /**
     * Helper that walks the class hierarchy looking for a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: invoke the method under test
        mic.createAppenderBags();

        // Assert: the private field that holds the appender‑bag map must be non‑null,
        // be of type java.util.Map and be initially empty.
        Field bagMapField = findFieldInHierarchy(ModelInterpretationContext.class, "appenderBagMap");
        Object bagMapObj = bagMapField.get(mic);

        assertNotNull("appenderBagMap should have been created", bagMapObj);
        assertTrue("appenderBagMap should be a Map", bagMapObj instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, ?> bagMap = (Map<String, ?>) bagMapObj;
        assertTrue("appenderBagMap should be empty after creation", bagMap.isEmpty());

        // Verify that a second call does not replace the map (idempotent behaviour)
        mic.createAppenderBags();
        Object bagMapObj2 = bagMapField.get(mic);
        assertSame("Second call should not replace the existing map", bagMapObj, bagMapObj2);
    }
}
