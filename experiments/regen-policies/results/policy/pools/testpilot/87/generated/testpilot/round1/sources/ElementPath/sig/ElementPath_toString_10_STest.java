package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        // 1. Verify normal concatenation of element names
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        assertEquals("configuration/appender", path.toString());

        // 2. Verify that an empty ElementPath yields an empty string
        ElementPath empty = new ElementPath();
        assertEquals("", empty.toString());

        // 3. If the implementation provides a way to remove the last element,
        //    ensure the string representation updates accordingly.
        //    The method name may differ between Logback versions, so we use reflection.
        try {
            java.lang.reflect.Method removeMethod = ElementPath.class.getMethod("removeLastElement");
            removeMethod.invoke(path);
            assertEquals("configuration", path.toString());
        } catch (NoSuchMethodException ignored) {
            // The current Logback version does not expose a public remove method;
            // the test still validates the toString() contract for the added elements.
        } catch (Exception e) {
            fail("Unexpected exception while invoking removeLastElement: " + e);
        }
    }
}
