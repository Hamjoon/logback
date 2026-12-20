package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextUtil#getFilenameCollisionMap(Context)}.
 */
public class ContextUtil_getFilenameCollisionMap_2_SBTest {

    @Test
    public void testGetFilenameCollisionMap() {
        // 1. Null context should yield null.
        assertNull("When context is null the method must return null",
                ContextUtil.getFilenameCollisionMap(null));

        // 2. Context without the map attribute should also return null.
        Context emptyContext = Mockito.mock(Context.class);
        Mockito.when(emptyContext.getObject(ContextUtil.FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        assertNull("When the context does not contain the map the method must return null",
                ContextUtil.getFilenameCollisionMap(emptyContext));

        // 3. Context that holds a map should return the exact same map instance.
        Context populatedContext = Mockito.mock(Context.class);
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("file1.log", "file1-1.log");
        expectedMap.put("file2.log", "file2-1.log");
        Mockito.when(populatedContext.getObject(ContextUtil.FA_FILENAME_COLLISION_MAP)).thenReturn(expectedMap);

        Map<String, String> actualMap = ContextUtil.getFilenameCollisionMap(populatedContext);
        assertThat("The returned map should be the same instance stored in the context",
                actualMap, sameInstance(expectedMap));
        assertThat("The map should contain the expected entries",
                actualMap.entrySet(), hasItems(
                        hasEntry(equalTo("file1.log"), equalTo("file1-1.log")),
                        hasEntry(equalTo("file2.log"), equalTo("file2-1.log"))
                ));
    }
}
