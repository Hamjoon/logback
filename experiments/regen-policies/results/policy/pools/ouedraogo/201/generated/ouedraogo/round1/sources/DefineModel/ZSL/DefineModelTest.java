package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefineModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code scopeStr}</li>
 *   <li>Protected {@code makeNewInstance()} – accessed via reflection</li>
 *   <li>Protected {@code mirror(Model)} – accessed via reflection and verified that
 *       both the {@code DefineModel} specific field and the inherited fields are copied.</li>
 *   <li>{@code equals(Object)} and {@code hashCode()} contract, including null handling
 *       and different class comparison.</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created through their public
 * constructors.  Reflection is employed only to reach the protected members
 * required by the test specifications.
 */
public class DefineModelTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testScopeStrGetterSetter() {
        DefineModel model = new DefineModel();
        assertNull("Initially scopeStr should be null", model.getScopeStr());

        model.setScopeStr("global");
        assertEquals("Getter should return the value set by setter", "global", model.getScopeStr());

        model.setScopeStr(null);
        assertNull("Setter should allow resetting to null", model.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        DefineModel original = new DefineModel();
        original.setName("orig");
        original.setScopeStr("origScope");

        // invoke protected makeNewInstance()
        DefineModel newInstance = (DefineModel) invokeProtected(original, "makeNewInstance",
                new Class<?>[0]);

        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertTrue("Returned object must be an instance of DefineModel", newInstance instanceof DefineModel);
        // New instance should have default (null) values
        assertNull(newInstance.getName());
        assertNull(newInstance.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() throws Exception {
        // Prepare source model with a mixture of fields set
        DefineModel source = new DefineModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.setScopeStr("sourceScope");

        // add a sub‑model to ensure the list is also mirrored by the super implementation
        Model sub = new Model() {}; // anonymous concrete subclass of Model
        source.addSubModel(sub);

        // Target model starts empty
        DefineModel target = new DefineModel();
        target.setName("targetName"); // different initial values to verify overwrite
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.setScopeStr("targetScope");

        // invoke protected mirror()
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        // Verify that all inherited fields have been copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("ClassName should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("LineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());

        // Verify that the DefineModel specific field is mirrored
        assertEquals("scopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());

        // Verify sub‑models are mirrored (same reference, as ComponentModel.mirror copies the list reference)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertSame("Sub‑model list reference should be the same after mirroring", sourceSubs, targetSubs);
        assertEquals("Sub‑model list size should match", sourceSubs.size(), targetSubs.size());
        assertSame("Contained sub‑model should be the same instance", sub, targetSubs.get(0));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        DefineModel a = new DefineModel();
        a.setName("model");
        a.setClassName("com.example.Model");
        a.setTag("tag");
        a.setLineNumber(10);
        a.setScopeStr("scope");

        DefineModel b = new DefineModel();
        b.setName("model");
        b.setClassName("com.example.Model");
        b.setTag("tag");
        b.setLineNumber(10);
        b.setScopeStr("scope");

        // Reflexive, symmetric, transitive basics
        assertTrue("Object must be equal to itself", a.equals(a));
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change scopeStr – should break equality
        b.setScopeStr("differentScope");
        assertFalse("Objects with different scopeStr must not be equal", a.equals(b));
        // hashCodes may differ; not required but we check they are likely different
        assertNotEquals("HashCodes should differ when state differs", a.hashCode(), b.hashCode());

        // Null handling
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different class handling
        ComponentModel other = new ComponentModel();
        other.setName("model");
        other.setClassName("com.example.Model");
        assertFalse("Objects of different classes must not be equal", a.equals(other));
    }

    @Test
    public void testEqualsHandlesNullScopeStr() {
        DefineModel a = new DefineModel();
        a.setName("n");
        a.setScopeStr(null);

        DefineModel b = new DefineModel();
        b.setName("n");
        b.setScopeStr(null);

        assertTrue("Both objects have null scopeStr and same super state – should be equal", a.equals(b));
        assertEquals("HashCodes must match for equal objects", a.hashCode(), b.hashCode());

        b.setScopeStr("nonNull");
        assertFalse("One null scopeStr vs non‑null – should not be equal", a.equals(b));
    }
}
