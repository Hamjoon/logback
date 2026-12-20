package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_STest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // Use a real Context implementation so we can inspect its internal object map
        Context context = new ContextBase();

        // First call should create a new map and store it in the context
        Map<String, FileNamePattern> map1 = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("The returned map should not be null", map1);
        assertTrue("The newly created map should be empty", map1.isEmpty());

        // Put a sample entry into the map
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        map1.put("sampleKey", pattern);

        // A second call should return the *same* map instance with the previously added entry
        Map<String, FileNamePattern> map2 = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Subsequent calls must return the same map instance", map1, map2);
        assertEquals("Map should contain exactly one entry", 1, map2.size());
        assertSame("The stored FileNamePattern should be the one we added", pattern, map2.get("sampleKey"));
    }
}
