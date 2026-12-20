package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test that {@link ElementPath#toStableString()} returns a cached stable string.
 * The test uses reflection to add elements because the exact method name for
 * adding elements may vary between different Logback versions.
 */
public class ElementPath_toStableString_9_STest {

    @Test
    public void testToStableString() throws Exception {
        // Create a fresh ElementPath and populate it with two elements.
        ElementPath path = new ElementPath();
        addElement(path, "first");
        addElement(path, "second");

        // The stable string should reflect the current elements.
        String stableBefore = path.toStableString();
        assertEquals("/first/second", stableBefore);

        // Modify the path after the first call to toStableString.
        addElement(path, "third");

        // The stable string must remain unchanged because it is cached.
        String stableAfter = path.toStableString();
        assertEquals(stableBefore, stableAfter);
    }

    /**
     * Adds an element to the given {@link ElementPath} using reflection.
     * This works with both {@code addElement(Object)} and {@code add(Object)}
     * method signatures that may exist in different Logback releases.
     *
     * @param path    the ElementPath instance
     * @param element the element to add
     * @throws Exception if neither expected method is found or invocation fails
     */
    private void addElement(ElementPath path, String element) throws Exception {
        Method addMethod;
        try {
            // Preferred method name in recent Logback versions
            addMethod = ElementPath.class.getMethod("addElement", Object.class);
        } catch (NoSuchMethodException e) {
            // Fallback for older versions that expose a generic add method
            addMethod = ElementPath.class.getMethod("add", Object.class);
        }
        addMethod.invoke(path, element);
    }
}
