package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_SBTest {

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() throws Exception {
        // -------------------------------------------------
        // 1️⃣  Collision scenario
        // -------------------------------------------------
        // Mock Context that returns a pre‑populated collision map
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("otherAppender", "test.log");               // same file as the appender under test
        Mockito.when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP))
               .thenReturn(collisionMap);

        // Create a concrete FileAppender instance (generic type is irrelevant for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Inject the mocked context
        appender.setContext(mockContext);
        // Set the appender name (used as the key in the map)
        appender.setName("myAppender");

        // Bypass the real setFile() to avoid I/O – set the private field directly
        Field fileNameField = FileAppender.class.getDeclaredField("fileName");
        fileNameField.setAccessible(true);
        fileNameField.set(appender, "test.log");

        // Invoke the protected method via reflection
        Method checkMethod = FileAppender.class.getDeclaredMethod(
                "checkForFileCollisionInPreviousFileAppenders");
        checkMethod.setAccessible(true);
        boolean collisionDetected = (Boolean) checkMethod.invoke(appender);

        // Verify that a collision was reported and that the map now also contains the current appender
        assertTrue("Collision should be detected when another appender uses the same file", collisionDetected);
        assertEquals("Map must contain entry for the current appender after the check",
                "test.log", collisionMap.get("myAppender"));

        // -------------------------------------------------
        // 2️⃣  No‑collision scenario
        // -------------------------------------------------
        // New, clean map – no entry for the file we will use
        Map<String, String> freshMap = new HashMap<>();
        Mockito.when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP))
               .thenReturn(freshMap);

        // New appender instance
        FileAppender<Object> appenderNoCollision = new FileAppender<>();
        appenderNoCollision.setContext(mockContext);
        appenderNoCollision.setName("uniqueAppender");
        fileNameField.set(appenderNoCollision, "unique.log");

        // Invoke the method again
        boolean noCollision = (Boolean) checkMethod.invoke(appenderNoCollision);

        // Verify that no collision is reported and that the map now holds the new entry
        assertFalse("No collision should be detected when the file is unique", noCollision);
        assertEquals("Map must contain the newly registered file",
                "unique.log", freshMap.get("uniqueAppender"));
    }
}
