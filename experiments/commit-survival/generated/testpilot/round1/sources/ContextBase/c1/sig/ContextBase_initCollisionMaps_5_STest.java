package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests the protected {@code initCollisionMaps()} method of {@link ContextBase}.
 * The test verifies that:
 * <ul>
 *   <li>When two objects of the same concrete class are present, the class‑collision map does not retain the entry.</li>
 *   <li>When two objects have the same simple class name (different packages), the name‑collision map does not retain the entry.</li>
 *   <li>When there is no collision, both maps contain the expected entries.</li>
 * </ul>
 */
public class ContextBase_initCollisionMaps_5_STest {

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
        Field classMapField = ContextBase.class.getDeclaredField("objectMapByClass");
        classMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> classMap = (Map<String, Object>) classMapField.get(ctx);

        Field nameMapField = ContextBase.class.getDeclaredField("objectMapByName");
        nameMapField.setAccessible(true);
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
