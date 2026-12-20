package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBase_initCollisionMaps_5_STest {

    /**
     * Helper that tries to locate a declared field using a list of possible names.
     * The first name that matches a field in the given class is returned.
     *
     * @param clazz the class to search
     * @param possibleNames possible field names
     * @return the {@link Field} object
     * @throws NoSuchFieldException if none of the names match
     */
    private static Field findField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        throw new NoSuchFieldException("None of the field names " + String.join(", ", possibleNames) + " exist in " + clazz);
    }

    @Test
    public void testInitCollisionMaps() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ContextBase instance and populate it with objects that
        //    will cause class‑ and name‑collisions as well as a non‑colliding entry.
        // -----------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // two objects of the same concrete class -> class collision
        ctx.putObject("list1", new java.util.ArrayList<>());
        ctx.putObject("list2", new java.util.ArrayList<>());

        // two objects with the same simple name ("Date") but different packages -> name collision
        ctx.putObject("utilDate", new java.util.Date());
        ctx.putObject("sqlDate", new java.sql.Date(System.currentTimeMillis()));

        // a single object with a unique class and name -> no collision
        ctx.putObject("greeting", "hello world");

        // -----------------------------------------------------------------
        // 2. Invoke the protected initCollisionMaps() via reflection.
        // -----------------------------------------------------------------
        Method initMethod = ContextBase.class.getDeclaredMethod("initCollisionMaps");
        initMethod.setAccessible(true);
        initMethod.invoke(ctx);

        // -----------------------------------------------------------------
        // 3. Access the internal collision maps via reflection.
        // -----------------------------------------------------------------
        // The field names have changed across Logback versions.  We therefore
        // try the historic names first and fall back to the newer ones.
        Field classMapField = findField(ContextBase.class,
                "objectMapByClass",          // Logback ≤ 1.2.x
                "objectMapByClassName");      // Logback ≥ 1.3.x

        @SuppressWarnings("unchecked")
        Map<String, Object> classMap = (Map<String, Object>) classMapField.get(ctx);

        Field nameMapField = findField(ContextBase.class,
                "objectMapByName",           // Logback ≤ 1.2.x
                "objectMapBySimpleName");    // Logback ≥ 1.3.x

        @SuppressWarnings("unchecked")
        Map<String, Object> nameMap = (Map<String, Object>) nameMapField.get(ctx);

        // -----------------------------------------------------------------
        // 4. Assertions
        // -----------------------------------------------------------------

        // ---- No‑collision entry (String) should be present in both maps ----
        assertThat("Class map must contain java.lang.String entry",
                classMap, hasKey(java.lang.String.class.getName()));
        assertThat("Name map must contain simple name 'String'",
                nameMap, hasKey("String"));
        assertThat("Name map entry for 'String' must be the original object",
                nameMap.get("String"), is("hello world"));

        // ---- Class collision (ArrayList) must be removed from class map ----
        assertThat("Class map must NOT contain java.util.ArrayList after collision handling",
                classMap, not(hasKey(java.util.ArrayList.class.getName())));

        // ---- Name collision (Date) must be removed from name map ----
        assertThat("Name map must NOT contain simple name 'Date' after collision handling",
                nameMap, not(hasKey("Date")));

        // ---- Both Date classes should still be present in the class map ----
        assertThat("Class map must contain java.util.Date entry",
                classMap, hasKey(java.util.Date.class.getName()));
        assertThat("Class map must contain java.sql.Date entry",
                classMap, hasKey(java.sql.Date.class.getName()));
    }
}
