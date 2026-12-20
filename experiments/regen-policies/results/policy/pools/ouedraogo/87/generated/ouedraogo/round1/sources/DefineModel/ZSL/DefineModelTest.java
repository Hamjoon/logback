package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link DefineModel}
     * so that they can be invoked directly from the test cases.
     */
    private static class TestableDefineModel extends DefineModel {
        @Override
        public DefineModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGetSetScopeStr() {
        DefineModel dm = new DefineModel();
        assertNull("Initially scopeStr should be null", dm.getScopeStr());

        String scope = "myScope";
        dm.setScopeStr(scope);
        assertEquals("Getter should return the value set by setter", scope, dm.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableDefineModel prototype = new TestableDefineModel();
        prototype.setName("proto");
        prototype.setClassName("proto.Class");
        prototype.setTag("protoTag");
        prototype.setLineNumber(123);
        prototype.addText("some body");
        prototype.setScopeStr("protoScope");

        DefineModel newInstance = prototype.makeNewInstance();

        // Verify that a new instance is created (different reference)
        assertNotSame("makeNewInstance should return a new instance", prototype, newInstance);

        // Verify that all fields are at their default (null / 0) values
        assertNull("Name should be null in the new instance", newInstance.getName());
        assertNull("ClassName should be null in the new instance", newInstance.getClassName());
        assertNull("Tag should be null in the new instance", newInstance.getTag());
        assertEquals("LineNumber should be 0 in the new instance", 0, newInstance.getLineNumber());
        assertTrue("Body text should be empty in the new instance", newInstance.getBodyText() == null || newInstance.getBodyText().isEmpty());
        assertNull("scopeStr should be null in the new instance", newInstance.getScopeStr());
        assertTrue("SubModels list should be empty", newInstance.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Build source model with a variety of fields set
        DefineModel source = new DefineModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("source body");
        source.setScopeStr("sourceScope");

        // add a sub‑model to verify that sub‑models are also mirrored (as per Model.mirror)
        Model subModel = new Model();
        subModel.setName("sub");
        source.addSubModel(subModel);

        // Target model that will receive the mirrored state
        TestableDefineModel target = new TestableDefineModel();
        target.setName("targetName"); // different initial values to ensure they are overwritten
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("target body");
        target.setScopeStr("targetScope");

        // Perform the mirror operation
        target.invokeMirror(source);

        // Verify that all fields from the source are now present in the target
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("ClassName should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("LineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("scopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());

        // Sub‑models list should be a shallow copy (same instances)
        assertEquals("Sub‑model count should be mirrored", source.getSubModels().size(), target.getSubModels().size());
        assertSame("Sub‑model instance should be the same after mirroring", source.getSubModels().get(0), target.getSubModels().get(0));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setClassName("some.Class");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("body");
        a.setScopeStr("scope");

        DefineModel b = new DefineModel();
        b.setName("name");
        b.setClassName("some.Class");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("body");
        b.setScopeStr("scope");

        // Reflexive
        assertTrue("Object should be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));

        // Transitive
        DefineModel c = new DefineModel();
        c.setName("name");
        c.setClassName("some.Class");
        c.setTag("tag");
        c.setLineNumber(10);
        c.addText("body");
        c.setScopeStr("scope");
        assertTrue("b should equal c", b.equals(c));
        assertTrue("a should equal c", a.equals(c));

        // Hash code consistency
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
        assertEquals("Equal objects must have same hashCode", b.hashCode(), c.hashCode());

        // Change a field that participates in equality (scopeStr)
        b.setScopeStr("differentScope");
        assertFalse("Objects with different scopeStr should not be equal", a.equals(b));
        // Hash codes may differ, but they are not required to be different; we just ensure they are not forced equal
        assertNotEquals("Hash codes should differ after changing significant field", a.hashCode(), b.hashCode());

        // Change a super‑class field (name) and verify inequality
        c.setName("differentName");
        assertFalse("Objects with different name should not be equal", a.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        DefineModel dm = new DefineModel();
        dm.setName("name");
        dm.setScopeStr("scope");

        assertFalse("Equals should return false when compared with null", dm.equals(null));

        // Compare with an instance of a different class (ComponentModel)
        ComponentModel other = new ComponentModel();
        other.setName("name"); // set same name to isolate class difference
        assertFalse("Equals should return false when compared with different class", dm.equals(other));
    }
}
