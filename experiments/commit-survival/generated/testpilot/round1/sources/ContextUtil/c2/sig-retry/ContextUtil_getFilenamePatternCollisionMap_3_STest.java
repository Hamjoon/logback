package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_STest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // -----------------------------------------------------------------
        // 1. Prepare a mock Context that initially returns null for any key
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getObject(Mockito.anyString())).thenReturn(null);

        // -----------------------------------------------------------------
        // 2. First call – a new map must be created and stored in the context
        // -----------------------------------------------------------------
        Map<String, FileNamePattern> firstMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("The returned map should not be null", firstMap);
        assertTrue("The newly created map should be empty", firstMap.isEmpty());

        // Capture the arguments passed to putObject
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context, Mockito.times(1))
               .putObject(keyCaptor.capture(), valueCaptor.capture());

        String storedKey = keyCaptor.getValue();
        Object storedObject = valueCaptor.getValue();

        assertSame("The map stored in the context must be the same instance returned", firstMap, storedObject);
        assertTrue("Stored object must be a Map", storedObject instanceof Map);
        assertNotNull("The key used to store the map must not be null", storedKey);

        // -----------------------------------------------------------------
        // 3. Add an entry to the map – we will later verify that the same
        //    instance is returned on the second call
        // -----------------------------------------------------------------
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        firstMap.put("myKey", pattern);
        assertEquals("Map should contain the inserted entry", 1, firstMap.size());

        // -----------------------------------------------------------------
        // 4. Second call – the context should now return the existing map
        // -----------------------------------------------------------------
        Mockito.when(context.getObject(storedKey)).thenReturn(firstMap);
        Map<String, FileNamePattern> secondMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);
        assertThat("The map must still contain the previously added entry",
                secondMap, hasEntry(equalTo("myKey"), sameInstance(pattern)));

        // -----------------------------------------------------------------
        // 5. Verify that putObject was not invoked a second time
        // -----------------------------------------------------------------
        Mockito.verify(context, Mockito.times(1))
               .putObject(Mockito.eq(storedKey), Mockito.any());
    }
}
