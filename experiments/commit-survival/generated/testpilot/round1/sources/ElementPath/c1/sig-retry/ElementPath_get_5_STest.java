package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class ElementPath_get_5_STest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create an ElementPath and populate it with known elements
        ElementPath path = new ElementPath();

        // The ElementPath class in the version used by the tests does not expose a public
        // add(String) method.  To keep the test independent of the exact API we add the
        // elements via reflection, trying the most common method names.
        Method addMethod;
        try {
            // Newer Logback versions expose a public add(String) method.
            addMethod = ElementPath.class.getMethod("add", String.class);
        } catch (NoSuchMethodException e) {
            // Older versions use a method named push(String) instead.
            addMethod = ElementPath.class.getMethod("push", String.class);
        }

        // Populate the path.
        addMethod.invoke(path, "configuration");
        addMethod.invoke(path, "appender");
        addMethod.invoke(path, "encoder");

        // Act & Assert: verify that get returns the correct element for each valid index
        assertEquals("configuration", path.get(0));
        assertEquals("appender", path.get(1));
        assertEquals("encoder", path.get(2));

        // Assert: requesting an index beyond the current size should throw IndexOutOfBoundsException
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Assert: requesting a negative index should also throw IndexOutOfBoundsException
        try {
            path.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
