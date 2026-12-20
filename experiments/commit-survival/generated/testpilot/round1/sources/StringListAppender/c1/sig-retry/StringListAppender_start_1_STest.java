package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a fresh instance – it should not be started yet.
        StringListAppender appender = new StringListAppender();
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports itself as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The internal list that collects logged strings must be non‑null and empty.
        // StringListAppender does not expose a public getter, so we reach the
        // private field via reflection.
        Field listField = StringListAppender.class.getDeclaredField("stringList");
        listField.setAccessible(true);
        Object listObj = listField.get(appender);

        assertNotNull("String list should be initialized after start()", listObj);
        assertTrue("String list should be empty after start()", ((List<?>) listObj).isEmpty());
    }
}
