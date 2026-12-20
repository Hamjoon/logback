package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_STest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // -----------------------------------------------------------------
        // 1. Context without a pre‑existing map – the method must create one.
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // sanity check: the object should not be present yet
        assertNull("Map should not exist before the call",
                context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP));

        // invoke the method under test
        Map<String, FileNamePattern> firstMap = ContextUtil.getFilenamePatternCollisionMap(context);

        // verify a new map was created, stored in the context and is empty
        assertNotNull("Returned map must not be null", firstMap);
        assertTrue("Returned map must be empty initially", firstMap.isEmpty());

        Object stored = context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP);
        assertSame("The map stored in the context must be the same instance returned",
                firstMap, stored);

        // -----------------------------------------------------------------
        // 2. Mutate the map and ensure subsequent calls return the same instance.
        // -----------------------------------------------------------------
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log");
        firstMap.put("myKey", pattern);

        Map<String, FileNamePattern> secondMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Subsequent call must return the same map instance", firstMap, secondMap);
        assertEquals("Map must contain the entry we added", pattern, secondMap.get("myKey"));

        // -----------------------------------------------------------------
        // 3. Pre‑populate the context with a custom map and verify it is returned.
        // -----------------------------------------------------------------
        Map<String, FileNamePattern> customMap = new HashMap<>();
        FileNamePattern otherPattern = new FileNamePattern("other-%i.log");
        customMap.put("otherKey", otherPattern);
        context.putObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP, customMap);

        Map<String, FileNamePattern> thirdMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("When a map is already present, it must be returned unchanged", customMap, thirdMap);
        assertEquals("Custom map must retain its content", otherPattern, thirdMap.get("otherKey"));
    }
}
