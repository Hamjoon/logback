package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_initCollisionMaps_5_SBTest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps()} method.
     */
    private static class TestContext extends ContextBase {
        void invokeInitCollisionMaps() {
            // call the protected method from the superclass
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() {
        // Arrange
        TestContext ctx = new TestContext();

        // Act
        ctx.invokeInitCollisionMaps();

        // Assert
        Object faObj = ctx.getObject(ContextBase.FA_FILENAME_COLLISION_MAP);
        Object rfaObj = ctx.getObject(ContextBase.RFA_FILENAME_PATTERN_COLLISION_MAP);

        assertNotNull("FA filename collision map should be present", faObj);
        assertNotNull("RFA filename pattern collision map should be present", rfaObj);

        assertTrue("FA filename collision map should be a Map", faObj instanceof Map);
        assertTrue("RFA filename pattern collision map should be a Map", rfaObj instanceof Map);

        // The maps should be empty right after initialization
        @SuppressWarnings("unchecked")
        Map<String, String> faMap = (Map<String, String>) faObj;
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> rfaMap = (Map<String, FileNamePattern>) rfaObj;

        assertTrue("FA filename collision map should be empty", faMap.isEmpty());
        assertTrue("RFA filename pattern collision map should be empty", rfaMap.isEmpty());
    }
}
