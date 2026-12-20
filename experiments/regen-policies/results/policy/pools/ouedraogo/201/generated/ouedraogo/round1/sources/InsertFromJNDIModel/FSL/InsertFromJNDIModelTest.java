package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit 4 test suite for {@link InsertFromJNDIModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter contract</li>
 *   <li>Protected {@code makeNewInstance()} via {@code Model.duplicate()}</li>
 *   <li>{@code mirror(...)} copying semantics</li>
 *   <li>{@code equals(Object)} and {@code hashCode()} consistency</li>
 *   <li>Behaviour with {@code null} field values</li>
 * </ul>
 */
public class InsertFromJNDIModelTest {

    /**
     * Helper method to create a fully‑populated model instance.
     */
    private InsertFromJNDIModel createPopulatedModel() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs("myAs");
        m.setEnvEntryName("myEnvEntry");
        m.setScopeStr("myScope");
        // Populate some fields defined in the super class {@link Model}
        m.setTag("myTag");
        m.setLineNumber(123);
        m.addText("some body text");
        return m;
    }

    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Initially all custom fields should be null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // Set values
        model.setAs("alias");
        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        model.setScopeStr("global");

        // Verify getters return the same values
        assertEquals("alias", model.getAs());
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());
        assertEquals("global", model.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        InsertFromJNDIModel source = createPopulatedModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Ensure target starts with different values (or nulls)
        target.setAs("different");
        target.setEnvEntryName("different");
        target.setScopeStr("different");
        target.setTag("differentTag");
        target.setLineNumber(999);
        target.addText("different body");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that all custom fields are now equal to source's fields
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // Verify that the super‑class fields have also been mirrored
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        InsertFromJNDIModel original = createPopulatedModel();

        // Model.duplicate uses the protected makeNewInstance() internally
        Model copyModel = Model.duplicate(original);
        assertTrue(copyModel instanceof InsertFromJNDIModel);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) copyModel;

        // The copy must be a different instance
        assertNotSame(original, copy);

        // All fields (including those from Model) must be equal
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // Mutating the original must not affect the copy
        original.setAs("changed");
        original.setEnvEntryName(null);
        original.setTag("changedTag");
        original.addText("extra text");

        assertNotEquals(original.getAs(), copy.getAs());
        assertNotEquals(original.getEnvEntryName(), copy.getEnvEntryName());
        assertNotEquals(original.getTag(), copy.getTag());
        // Body text is additive; ensure the copy does not contain the extra text
        assertFalse(copy.getBodyText().contains("extra text"));
    }

    @Test
    public void testEqualsAndHashCodeWithNullFields() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // Both have null custom fields and default Model state → should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a single field and verify inequality
        a.setAs("onlyA");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Mirror the change into b and verify equality again
        b.setAs("onlyA");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsRespectsSuperClassEquality() {
        InsertFromJNDIModel a = createPopulatedModel();
        InsertFromJNDIModel b = createPopulatedModel();

        // Both objects have identical super‑class and subclass state → equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Modify a super‑class attribute only
        a.setTag("differentTag");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Bring the super‑class attribute back to the same value
        b.setTag("differentTag");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsAgainstDifferentClass() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Model other = new Model(); // plain Model instance

        // Different runtime classes → must be false
        assertFalse(model.equals(other));
        assertFalse(other.equals(model));
    }

    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        InsertFromJNDIModel instance = new InsertFromJNDIModel();

        // Use reflection to invoke the protected makeNewInstance()
        java.lang.reflect.Method method = InsertFromJNDIModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Object newInstance = method.invoke(instance);

        assertTrue(newInstance instanceof InsertFromJNDIModel);
        assertNotSame(instance, newInstance);
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        int initialHash = model.hashCode();

        model.setAs("value");
        int afterAsHash = model.hashCode();
        assertNotEquals(initialHash, afterAsHash);

        model.setEnvEntryName("env");
        int afterEnvHash = model.hashCode();
        assertNotEquals(afterAsHash, afterEnvHash);

        model.setScopeStr("scope");
        int finalHash = model.hashCode();
        assertNotEquals(afterEnvHash, finalHash);
    }

    @Test
    public void testToStringDoesNotThrow() {
        InsertFromJNDIModel model = createPopulatedModel();
        // Ensure toString() returns a non‑null, non‑empty string
        String s = model.toString();
        assertNotNull(s);
        assertFalse(s.isEmpty());
    }
}
