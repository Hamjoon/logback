package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_initCollisionMaps_5_SBTest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps()} method as a public one.
     */
    private static class TestableContext extends ContextBase {
        public void callInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() {
        TestableContext ctx = new TestableContext();

        // invoke the protected method via the public wrapper
        ctx.callInitCollisionMaps();

        // retrieve the two maps that initCollisionMaps should have put into the context
        Object faMapObj = ctx.getObject(FileNamePattern.FA_FILENAME_COLLISION_MAP);
        Object rfaMapObj = ctx.getObject(FileNamePattern.RFA_FILENAME_PATTERN_COLLISION_MAP);

        // both must be present
        assertNotNull("FA filename collision map should not be null", faMapObj);
        assertNotNull("RFA filename pattern collision map should not be null", rfaMapObj);

        // both must be instances of HashMap
        assertTrue("FA map should be a HashMap", faMapObj instanceof HashMap);
        assertTrue("RFA map should be a HashMap", rfaMapObj instanceof HashMap);

        // verify the generic‑type expectations at runtime (by inserting appropriate values)
        @SuppressWarnings("unchecked")
        Map<String, String> faMap = (Map<String, String>) faMapObj;
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> rfaMap = (Map<String, FileNamePattern>) rfaMapObj;

        // initially empty
        assertTrue("FA map should be empty after init", faMap.isEmpty());
        assertTrue("RFA map should be empty after init", rfaMap.isEmpty());

        // put a sample entry and verify it is stored correctly
        faMap.put("key1", "value1");
        assertEquals("value1", faMap.get("key1"));

        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", null);
        rfaMap.put("key2", pattern);
        assertSame("Stored pattern should be the same instance", pattern, rfaMap.get("key2"));
    }
}
