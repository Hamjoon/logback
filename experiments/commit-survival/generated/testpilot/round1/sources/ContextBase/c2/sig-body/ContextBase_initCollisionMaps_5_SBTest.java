package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Test for {@link ContextBase#initCollisionMaps()}.
 */
public class ContextBase_initCollisionMaps_5_SBTest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps} method.
     */
    private static class TestContext extends ContextBase {
        void callInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() {
        TestContext ctx = new TestContext();

        // Before initialization the maps should not be present
        assertNull("FA filename collision map should be null before init",
                ctx.getObject(ContextBase.FA_FILENAME_COLLISION_MAP));
        assertNull("RFA filename pattern collision map should be null before init",
                ctx.getObject(ContextBase.RFA_FILENAME_PATTERN_COLLISION_MAP));

        // Invoke the protected method
        ctx.callInitCollisionMaps();

        // After init the objects must be present
        Object faObj = ctx.getObject(ContextBase.FA_FILENAME_COLLISION_MAP);
        Object rfaObj = ctx.getObject(ContextBase.RFA_FILENAME_PATTERN_COLLISION_MAP);

        assertNotNull("FA filename collision map should be created", faObj);
        assertNotNull("RFA filename pattern collision map should be created", rfaObj);

        // Verify the types
        assertTrue("FA filename collision map should be a Map",
                faObj instanceof Map);
        assertTrue("RFA filename pattern collision map should be a Map",
                rfaObj instanceof Map);

        // Verify they are empty maps as per the implementation
        @SuppressWarnings("unchecked")
        Map<String, String> faMap = (Map<String, String>) faObj;
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> rfaMap = (Map<String, FileNamePattern>) rfaObj;

        assertTrue("FA filename collision map should be empty", faMap.isEmpty());
        assertTrue("RFA filename pattern collision map should be empty", rfaMap.isEmpty());
    }
}
