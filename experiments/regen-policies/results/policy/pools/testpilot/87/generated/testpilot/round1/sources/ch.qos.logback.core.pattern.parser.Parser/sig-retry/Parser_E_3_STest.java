package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Parser_E_3_STest {

    @Test
    public void testE() throws ScanException {
        // pattern that uses a composite converter (replace) with a nested simple converter (msg)
        Parser parser = new Parser("%replace(%msg){'foo','bar'}");

        // invoke the package‑private method E()
        Node node = parser.E();

        assertNotNull("The returned node must not be null", node);

        // ---- verify the outer node is a ReplacingCompositeConverter -----------------
        Class<?> outerType = (Class<?>) getPrivateField(node, "type");
        assertEquals("Outer node should be a ReplacingCompositeConverter",
                ReplacingCompositeConverter.class, outerType);

        // ---- verify it has exactly one child ---------------------------------------
        @SuppressWarnings("unchecked")
        List<Node> children = (List<Node>) getPrivateField(node, "children");
        assertThat("ReplacingCompositeConverter must have exactly one child", children, hasSize(1));

        Node child = children.get(0);
        assertNotNull("Child node must not be null", child);

        // ---- verify the child node corresponds to the %msg converter ----------------
        Class<?> childType = (Class<?>) getPrivateField(child, "type");
        // %msg is resolved to a MessageConverter (classic module).  We only check the simple name
        // to avoid a direct dependency on the classic module.
        assertThat("Child node should be a MessageConverter (or subclass)",
                childType.getSimpleName(), equalTo("MessageConverter"));
    }

    /**
     * Utility that uses reflection to read a (possibly private) field from an object,
     * walking up the class hierarchy if necessary.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     */
    private static Object getPrivateField(Object target, String fieldName) {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                // try superclass
                cls = cls.getSuperclass();
            } catch (Exception e) {
                throw new RuntimeException(
                        "Unable to access field '" + fieldName + "' on " + target.getClass(), e);
            }
        }
        throw new RuntimeException(
                "Field '" + fieldName + "' not found on class hierarchy of " + target.getClass());
    }
}
