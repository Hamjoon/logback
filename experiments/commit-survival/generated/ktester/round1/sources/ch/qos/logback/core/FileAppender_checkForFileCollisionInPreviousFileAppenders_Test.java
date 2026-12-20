package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_checkForFileCollisionInPreviousFileAppenders_Test {

    @Mock
    private Context // logback Context used by the appender
    mockContext;

    private TestableFileAppender appender;

    // the map stored in the context
    private Map<String, String> collisionMap;

    /**
     * A concrete subclass that makes the protected method visible and records collisions.
     */
    private static class TestableFileAppender extends FileAppender<Object> {

        private String lastErrorOptionName;

        private String lastErrorOptionValue;

        private String lastErrorAppenderName;

        @Override
        protected void addErrorForCollision(String optionName, String optionValue, String appenderName) {
            this.lastErrorOptionName = optionName;
            this.lastErrorOptionValue = optionValue;
            this.lastErrorAppenderName = appenderName;
        }

        /**
         * Expose the protected method for the test
         */
        boolean invokeCheckForFileCollision() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }

        /**
         * Getters for verification
         */
        String getLastErrorOptionName() {
            return lastErrorOptionName;
        }

        String getLastErrorOptionValue() {
            return lastErrorOptionValue;
        }

        String getLastErrorAppenderName() {
            return lastErrorAppenderName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh map for each test
        collisionMap = new HashMap<>();
        // configure the mock context to return the map when asked for the collision map
        // use lenient stubbing so that tests which do not hit this stub do not fail
        lenient().when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(collisionMap);
        // create the appender and inject the mocked context
        appender = new TestableFileAppender();
        appender.setContext(mockContext);
        // give the appender a deterministic name (used as the key in the map)
        appender.setName("testAppender");
    }

    @Test
    void whenFileNameIsNull_thenNoCollisionAndMapUnchanged() {
        // fileName is null by default
        boolean result = appender.invokeCheckForFileCollision();
        assertFalse(result, "Method should return false when fileName is null");
        assertTrue(collisionMap.isEmpty(), "Collision map must stay untouched");
    }

    @Test
    void whenNoCollisionMapInContext_thenReturnsFalseAndDoesNotCreateMapEntry() {
        // make the context return null for the map
        when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP)).thenReturn(null);
        // set a non‑null fileName
        appender.setFile("someFile.log");
        boolean result = appender.invokeCheckForFileCollision();
        assertFalse(result, "Method should return false when map is absent");
        // because the map is null, we cannot expect any entry to be added
        verify(mockContext, times(1)).getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
    }

    @Test
    void whenNoCollisionDetected_thenReturnsFalseAndAddsOwnEntryToMap() {
        appender.setFile("uniqueFile.log");
        // pre‑populate map with a different file to ensure no false positive
        collisionMap.put("otherAppender", "otherFile.log");
        boolean result = appender.invokeCheckForFileCollision();
        assertFalse(result, "No collision should be detected");
        assertEquals("uniqueFile.log", collisionMap.get("testAppender"), "Appender's own entry must be added to the map");
        // no error should have been recorded
        assertNull(appender.getLastErrorOptionName());
    }

    @Test
    void whenCollisionDetected_thenReturnsTrueAndRecordsError() {
        appender.setFile("sharedFile.log");
        // another appender already uses the same file
        collisionMap.put("otherAppender", "sharedFile.log");
        boolean result = appender.invokeCheckForFileCollision();
        assertTrue(result, "Collision should be detected");
        // verify that the error information was captured by the overridden method
        assertEquals("File", appender.getLastErrorOptionName(), "Option name should be 'File'");
        assertEquals("sharedFile.log", appender.getLastErrorOptionValue(), "Option value should be the colliding file name");
        assertEquals("otherAppender", appender.getLastErrorAppenderName(), "Appender name that caused the collision");
        // even after collision the current appender should still be recorded
        assertEquals("sharedFile.log", collisionMap.get("testAppender"));
    }

    @Test
    void whenNameIsNull_noCollisionAndMapUnchanged() {
        // set fileName but keep appender name null
        appender.setFile("lonelyFile.log");
        // make the name null
        appender.setName(null);
        // map contains a different entry
        collisionMap.put("otherAppender", "otherFile.log");
        boolean result = appender.invokeCheckForFileCollision();
        assertFalse(result, "No collision should be detected");
        // because name is null, the method must not add its own entry
        assertFalse(collisionMap.containsKey(null), "Map must not contain a null key");
        assertFalse(collisionMap.containsKey("testAppender"), "Map must not contain the appender's entry when name is null");
        // no error should have been recorded
        assertNull(appender.getLastErrorOptionName());
    }

    @Test
    void whenCollisionDetected_nameNull_returnsTrueAndDoesNotAddOwnEntry() {
        // set up a collision and keep name null
        appender.setFile("conflictFile.log");
        // name is null
        appender.setName(null);
        collisionMap.put("otherAppender", "conflictFile.log");
        boolean result = appender.invokeCheckForFileCollision();
        assertTrue(result, "Collision should be detected even when name is null");
        // verify error details
        assertEquals("File", appender.getLastErrorOptionName());
        assertEquals("conflictFile.log", appender.getLastErrorOptionValue());
        assertEquals("otherAppender", appender.getLastErrorAppenderName());
        // map must not contain an entry for the current appender because name is null
        assertFalse(collisionMap.containsKey(null), "Map must not contain a null key");
        assertFalse(collisionMap.containsKey("testAppender"), "Map must not contain the appender's entry when name is null");
    }
}
