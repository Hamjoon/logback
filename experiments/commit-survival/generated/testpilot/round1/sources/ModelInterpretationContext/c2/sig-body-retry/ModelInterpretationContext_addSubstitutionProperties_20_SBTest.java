package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_SBTest {

    /**
     * Retrieves a {@code Field} with the given {@code name} from the supplied {@code clazz}
     * or any of its super‑classes. The field is made accessible before being returned.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@code Field} object
     * @throws NoSuchFieldException if the field cannot be found in the class hierarchy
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
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testAddSubstitutionProperties() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a ModelInterpretationContext instance.
        // The real class expects a Context and a Model; we can safely pass
        // nulls because the method under test does not touch them.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null, (Model) null);

        // -----------------------------------------------------------------
        // Access the private substitutionProperties map via reflection.
        // The field is declared in a superclass, therefore we search the
        // whole hierarchy.
        // -----------------------------------------------------------------
        Field subPropsField = findFieldInHierarchy(ModelInterpretationContext.class, "substitutionProperties");
        @SuppressWarnings("unchecked")
        Map<String, String> subPropsMap = (Map<String, String>) subPropsField.get(mic);
        assertNotNull("substitutionProperties map should be initialised", subPropsMap);
        int initialSize = subPropsMap.size();

        // -----------------------------------------------------------------
        // 1) Call with null – the method should simply return without
        //    touching the map.
        // -----------------------------------------------------------------
        mic.addSubstitutionProperties(null);
        assertEquals("Map size must stay unchanged after null argument", initialSize, subPropsMap.size());

        // -----------------------------------------------------------------
        // 2) Call with a non‑null Properties instance.
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("host", "localhost");
        props.setProperty("port", "8080");

        mic.addSubstitutionProperties(props);

        // Verify that each property has been added.
        assertEquals("Map size must increase by the number of properties added",
                initialSize + props.size(), subPropsMap.size());
        assertEquals("localhost", subPropsMap.get("host"));
        assertEquals("8080", subPropsMap.get("port"));
    }
}
