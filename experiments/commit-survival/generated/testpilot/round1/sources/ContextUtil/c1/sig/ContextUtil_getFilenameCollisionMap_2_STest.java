package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextUtil_getFilenameCollisionMap_2_STest {

    @Test
    public void testGetFilenameCollisionMap() {
        // Arrange – create a mock Context
        Context mockContext = mock(Context.class);

        // First call: the context does not contain a map yet (returns null)
        when(mockContext.getObject(CoreConstants.FILENAME_COLLISION_MAP)).thenReturn(null);

        // Act – invoke the method under test
        Map<String, String> firstMap = ContextUtil.getFilenameCollisionMap(mockContext);

        // Assert – a non‑null map must be created and stored in the context
        assertNotNull("The returned map should not be null", firstMap);
        // Capture the object that was put into the context
        ArgumentCaptor<Object> putCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockContext).putObject(eq(CoreConstants.FILENAME_COLLISION_MAP), putCaptor.capture());
        Object storedObject = putCaptor.getValue();
        assertTrue("Stored object should be a Map", storedObject instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, String> storedMap = (Map<String, String>) storedObject;
        assertSame("The map returned by the method should be the same instance stored in the context",
                storedMap, firstMap);

        // Simulate that the context now returns the stored map on subsequent look‑ups
        when(mockContext.getObject(CoreConstants.FILENAME_COLLISION_MAP)).thenReturn(storedMap);

        // Act – call the method a second time
        Map<String, String> secondMap = ContextUtil.getFilenameCollisionMap(mockContext);

        // Assert – the same map instance must be returned
        assertSame("Subsequent calls should return the same map instance", firstMap, secondMap);

        // Verify that modifications to the map are reflected across calls
        firstMap.put("key1", "value1");
        assertEquals("value1", secondMap.get("key1"));
    }
}
