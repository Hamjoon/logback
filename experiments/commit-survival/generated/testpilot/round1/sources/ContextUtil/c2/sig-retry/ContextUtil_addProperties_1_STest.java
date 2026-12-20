package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class ContextUtil_addProperties_1_STest {

    @Test
    public void testAddProperties() {
        // Arrange: create a mock Context that returns a known property map
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> propertyMap = new HashMap<>();
        propertyMap.put("testKey1", "testValue1");
        propertyMap.put("testKey2", "testValue2");
        // In Logback the Context interface exposes getCopyOfPropertyMap()
        Mockito.when(mockContext.getCopyOfPropertyMap()).thenReturn(propertyMap);

        // Use an instance of ContextUtil (its methods are not static)
        ContextUtil contextUtil = new ContextUtil();
        contextUtil.setContext(mockContext);

        // Act: invoke the method under test
        Properties props = new Properties();
        contextUtil.addProperties(props);

        // Assert: the properties supplied by the context are now present in the Properties object
        assertEquals("testValue1", props.getProperty("testKey1"));
        assertEquals("testValue2", props.getProperty("testKey2"));
        // Also verify that the number of entries matches the source map size
        assertEquals(propertyMap.size(), props.size());
    }
}
