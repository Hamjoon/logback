package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenameCollisionMap_2_SBTest {

    @Test
    public void testGetFilenameCollisionMap() {
        // 1. Verify that a null context returns null
        assertNull("Expected null when context is null", ContextUtil.getFilenameCollisionMap(null));

        // 2. Verify that a context containing a map returns that exact map
        @SuppressWarnings("unchecked")
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("key1", "value1");
        expectedMap.put("key2", "value2");

        // Stub the context to return the map for any attribute name (the actual key is internal to ContextUtil)
        Mockito.when(mockContext.getObject(Mockito.anyString())).thenReturn(expectedMap);

        Map<String, String> actualMap = ContextUtil.getFilenameCollisionMap(mockContext);
        assertSame("The map returned should be the same instance stored in the context", expectedMap, actualMap);

        // 3. Verify that when the context does not have the attribute, null is returned
        Context emptyContext = Mockito.mock(Context.class);
        // Stub the context to return null for any attribute name
        Mockito.when(emptyContext.getObject(Mockito.anyString())).thenReturn(null);
        assertNull("Expected null when the context does not contain the map",
                ContextUtil.getFilenameCollisionMap(emptyContext));
    }
}
