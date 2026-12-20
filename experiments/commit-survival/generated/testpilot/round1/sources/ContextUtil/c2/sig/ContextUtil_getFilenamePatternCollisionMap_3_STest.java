package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Map;

public class ContextUtil_getFilenamePatternCollisionMap_3_STest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // Create a mock Context
        Context context = Mockito.mock(Context.class);

        // 1st call: context does not contain the map yet (returns null)
        Mockito.when(context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP)).thenReturn(null);

        // Invoke the method – it should create a new map and store it in the context
        Map<String, FileNamePattern> firstMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("The returned map should not be null", firstMap);
        assertTrue("The newly created map should be empty", firstMap.isEmpty());

        // Capture the object that was put into the context
        ArgumentCaptor<Object> putCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context, Mockito.times(1))
               .putObject(Mockito.eq(CoreConstants.FILENAME_PATTERN_COLLISION_MAP), putCaptor.capture());

        Object storedObject = putCaptor.getValue();
        assertSame("The map stored in the context must be the same instance returned", firstMap, storedObject);
        assertTrue("Stored object must be a Map", storedObject instanceof Map);

        // Add an entry to the map to later verify that the same instance is returned
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log");
        firstMap.put("myKey", pattern);
        assertEquals("Map should contain the inserted entry", 1, firstMap.size());

        // 2nd call: now the context should return the existing map
        Mockito.when(context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP)).thenReturn(firstMap);
        Map<String, FileNamePattern> secondMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);
        assertThat("The map must still contain the previously added entry",
                secondMap, hasEntry(equalTo("myKey"), sameInstance(pattern)));

        // Verify that putObject is NOT called again
        Mockito.verify(context, Mockito.times(1))
               .putObject(Mockito.eq(CoreConstants.FILENAME_PATTERN_COLLISION_MAP), Mockito.any());
    }
}
