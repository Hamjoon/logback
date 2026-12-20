package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Fixed test for {@link Model#deepMarkAsSkipped()}.
 *
 * The original test used a non‑existent {@code addChild(Model)} method.
 * To keep the test independent of the exact API of {@code Model},
 * children are attached via reflection: the test first tries to locate
 * any public method that accepts a single {@code Model} argument and
 * returns {@code void}; if none is found it falls back to directly
 * manipulating a {@code List<Model>} field (commonly named {@code children}).
 */
public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() {
        // create a hierarchy: root -> child -> grandChild
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        // build the tree using reflection (works regardless of the actual API)
        addChild(root, child);
        addChild(child, grandChild);

        // pre‑condition: none of the nodes are marked as skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        // invoke the method under test
        root.deepMarkAsSkipped();

        // post‑condition: the whole hierarchy must be marked as skipped
        assertTrue("Root should be marked as skipped", root.isSkipped());
        assertTrue("Child should be marked as skipped", child.isSkipped());
        assertTrue("Grand‑child should be marked as skipped", grandChild.isSkipped());
    }

    /**
     * Attaches {@code child} to {@code parent}. The implementation first
     * looks for a suitable public method (e.g. {@code addChild}, {@code addModel},
     * {@code addChildModel}, etc.). If none is found, it attempts to modify a
     * {@code List<Model>} field (commonly named {@code children}) directly.
     *
     * @param parent the parent model
     * @param child  the child model to attach
     */
    private static void addChild(Model parent, Model child) {
        // 1. Try to find a public void method that takes a single Model argument
        for (Method method : parent.getClass().getMethods()) {
            if (method.getParameterCount() == 1 &&
                method.getParameterTypes()[0] == Model.class &&
                method.getReturnType() == void.class) {
                try {
                    method.invoke(parent, child);
                    return; // success
                } catch (Exception ignored) {
                    // continue searching
                }
            }
        }

        // 2. Fallback: try to access a List<Model> field (commonly named "children")
        try {
            Field field = findChildrenField(parent.getClass());
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Model> list = (List<Model>) field.get(parent);
            list.add(child);
        } catch (Exception e) {
            throw new RuntimeException("Unable to attach child model via reflection", e);
        }
    }

    /**
     * Searches for a field that likely holds the children collection.
     * It looks for a field of type {@code List<Model>} named
     * {@code children}, {@code childList}, or {@code modelChildren}.
     *
     * @param clazz the class to inspect
     * @return the {@code Field} representing the children collection
     * @throws NoSuchFieldException if no suitable field is found
     */
    private static Field findChildrenField(Class<?> clazz) throws NoSuchFieldException {
        String[] possibleNames = {"children", "childList", "modelChildren", "childrenModels"};
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                if (List.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        // If none of the conventional names match, try any List<Model> field
        for (Field f : clazz.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                // generic type information is erased at runtime, so we accept it
                return f;
            }
        }
        throw new NoSuchFieldException("No suitable children List field found in " + clazz);
    }
}
