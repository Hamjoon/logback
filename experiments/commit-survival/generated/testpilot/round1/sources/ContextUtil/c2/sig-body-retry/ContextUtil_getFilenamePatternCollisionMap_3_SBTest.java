package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_SBTest {

    @Test
    public void testGetFilenamePatternCollisionMap_NullContext() {
        // When the supplied context is null the utility should return null.
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_CreatesMapWhenAbsent() {
        // Context does not contain the collision map yet.
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.getObject(Mockito.anyString())).thenReturn(null);

        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(ctx);

        // The method must create a new (empty) map.
        assertNotNull("A new map should be created when none exists", map);
        assertTrue("The newly created map should be empty", map.isEmpty());

        // Verify that the newly created map is stored back into the context.
        Mockito.verify(ctx).putObject(Mockito.anyString(), Mockito.eq(map));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_ReturnsExistingMap() {
        // Context already holds a pre‑populated map.
        Context ctx = Mockito.mock(Context.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        expectedMap.put("myKey", mockPattern);

        Mockito.when(ctx.getObject(Mockito.anyString())).thenReturn(expectedMap);

        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(ctx);

        // The same instance should be returned.
        assertSame("The returned map should be the exact instance stored in the context",
                expectedMap, actualMap);
        assertEquals("Map should contain exactly one entry", 1, actualMap.size());
        assertThat(actualMap, hasEntry("myKey", mockPattern));
    }
}
