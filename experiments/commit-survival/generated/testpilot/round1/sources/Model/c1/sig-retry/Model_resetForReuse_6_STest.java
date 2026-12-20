package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link Model#resetForReuse()} method.
 *
 * The test creates a concrete {@link Model} subclass, adds a child to it,
 * verifies that the internal list that stores children is populated,
 * invokes {@code resetForReuse()}, and finally checks that the list has been
 * cleared. The test uses reflection to locate the list field because the
 * field is package‑private / protected in the real Logback source.
 */
public class Model_resetForReuse_6_STest {

    /**
     * Minimal concrete implementation of {@link Model} used for testing.
     * All abstract methods (if any) are implemented as no‑ops.
     */
    private static class TestModel extends Model {
        // No additional behaviour required for this test.
    }

    @Test
    public void testResetForReuse() throws Exception {
        // Arrange: create a parent model and a child model.
        TestModel parent = new TestModel();
        TestModel child = new TestModel();

        // Locate the internal List field that stores children and add the child manually.
        Field childrenField = findListField(Model.class);
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> childrenList = (List<Model>) childrenField.get(parent);
        childrenList.add(child);

        // Verify that the child was indeed added.
        assertEquals("Pre‑condition: parent should contain one child", 1, childrenList.size());

        // Act: reset the model for reuse.
        parent.resetForReuse();

        // Assert: the internal children list must be empty after reset.
        @SuppressWarnings("unchecked")
        List<Model> childrenAfter = (List<Model>) childrenField.get(parent);
        assertTrue("After resetForReuse() the children list must be empty", childrenAfter.isEmpty());

        // Additionally, ensure that the child's parent reference (if any) has been cleared.
        // Look for a field of type Model that could hold the parent reference.
        Field parentRef = findParentReferenceField(Model.class);
        if (parentRef != null) {
            parentRef.setAccessible(true);
            Object childParent = parentRef.get(child);
            assertNull("Child's parent reference should be cleared after reset", childParent);
        }
    }

    /**
     * Finds the first declared field of the given class that is assignable from {@link List}.
     *
     * @param clazz the class to inspect
     * @return the {@link Field} representing the list
     * @throws NoSuchFieldException if no such field exists
     */
    private static Field findListField(Class<?> clazz) throws NoSuchFieldException {
        for (Field f : clazz.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        throw new NoSuchFieldException("No List field found in " + clazz.getName());
    }

    /**
     * Finds a field that could hold a parent reference (i.e. a field of type {@link Model}
     * that is not the same as the class itself to avoid recursive self‑reference).
     *
     * @param clazz the class to inspect
     * @return the {@link Field} representing the parent reference, or {@code null} if none found
     */
    private static Field findParentReferenceField(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (Model.class.isAssignableFrom(f.getType()) && !f.getType().equals(clazz)) {
                return f;
            }
        }
        return null;
    }
}
