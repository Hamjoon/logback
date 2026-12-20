package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_SBTest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // 1. When the supplied Context is null the method must return null.
        assertNull("Expected null when context is null", ContextUtil.getFilenamePatternCollisionMap(null));

        // 2. When a Context contains a map under the expected key the same map must be returned.
        Context mockContext = Mockito.mock(Context.class);

        // Prepare a sample map with a single entry.
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
        expectedMap.put("sampleKey", pattern);

        // Stub the Context to return the map for the specific constant key.
        Mockito.when(mockContext.getObject(ContextUtil.RFA_FILENAME_PATTERN_COLLISION_MAP))
               .thenReturn(expectedMap);

        // Invoke the method under test.
        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContext);

        // Verify that the returned map is exactly the one we put into the mock.
        assertSame("The map returned should be the same instance stored in the context",
                   expectedMap, actualMap);

        // Verify that the Context was queried with the correct key.
        Mockito.verify(mockContext).getObject(ContextUtil.RFA_FILENAME_PATTERN_COLLISION_MAP);
    }
}
