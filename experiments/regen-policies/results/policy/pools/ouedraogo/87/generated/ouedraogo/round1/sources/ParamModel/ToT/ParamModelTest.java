package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /*** Helper to create a fully‑initialized ParamModel ***/
    private ParamModel createParam(String name, String value) {
        ParamModel p = new ParamModel();
        p.setName(name);          // method inherited from NamedModel / INamedModel
        p.setValue(value);
        return p;
    }

    // -----------------------------------------------------------------------
    //  makeNewInstance()
    // -----------------------------------------------------------------------
    @Test
    public void makeNewInstance_shouldReturnFreshParamModel() {
        ParamModel original = new ParamModel();
        original.setName("orig");
        original.setValue("v1");

        ParamModel copy = original.makeNewInstance();

        // Different instance
        assertNotSame(original, copy);
        // New instance should have default (null) fields – makeNewInstance does not copy state
        assertNull(copy.getName());
        assertNull(copy.getValue());
    }

    // -----------------------------------------------------------------------
    //  getValue() / setValue()
    // -----------------------------------------------------------------------
    @Test
    public void setValue_thenGetValue_shouldReturnSameString() {
        ParamModel p = new ParamModel();
        String testVal = "someValue";
        p.setValue(testVal);
        assertEquals(testVal, p.getValue());
    }

    @Test
    public void setValue_null_thenGetValue_shouldReturnNull() {
        ParamModel p = new ParamModel();
        p.setValue(null);
        assertNull(p.getValue());
    }

    // -----------------------------------------------------------------------
    //  mirror()
    // -----------------------------------------------------------------------
    @Test
    public void mirror_shouldCopyNameAndValue_fromSourceToTarget() {
        ParamModel source = createParam("sourceName", "sourceValue");
        ParamModel target = new ParamModel();
        target.setName("oldName");
        target.setValue("oldValue");

        // Perform mirroring
        target.mirror(source);

        // Verify that both name (from NamedModel) and value are copied
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());

        // Ensure that the target is still a distinct object
        assertNotSame(source, target);
    }

    @Test
    public void mirror_withNullValues_shouldHandleGracefully() {
        ParamModel source = createParam(null, null);
        ParamModel target = new ParamModel();
        target.setName("keepName");
        target.setValue("keepValue");

        target.mirror(source);

        // Nulls from source should overwrite target's previous state
        assertNull(target.getName());
        assertNull(target.getValue());
    }

    // -----------------------------------------------------------------------
    //  equals() – various scenarios
    // -----------------------------------------------------------------------
    @Test
    public void equals_sameInstance_shouldBeTrue() {
        ParamModel p = createParam("n", "v");
        assertTrue(p.equals(p));
    }

    @Test
    public void equals_null_shouldBeFalse() {
        ParamModel p = createParam("n", "v");
        assertFalse(p.equals(null));
    }

    @Test
    public void equals_differentClass_shouldBeFalse() {
        ParamModel p = createParam("n", "v");
        Model other = new Model(); // plain Model, not ParamModel
        assertFalse(p.equals(other));
    }

    @Test
    public void equals_differentNameOrValue_shouldBeFalse() {
        ParamModel p1 = createParam("name1", "value1");
        ParamModel p2 = createParam("name2", "value1"); // different name
        ParamModel p3 = createParam("name1", "value2"); // different value

        assertFalse(p1.equals(p2));
        assertFalse(p1.equals(p3));
    }

    @Test
    public void equals_sameNameAndValue_shouldBeTrue() {
        ParamModel p1 = createParam("sameName", "sameValue");
        ParamModel p2 = createParam("sameName", "sameValue");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1)); // symmetry
    }

    @Test
    public void equals_whenBothValuesNull_shouldBeTrueIfNamesEqual() {
        ParamModel p1 = createParam("name", null);
        ParamModel p2 = createParam("name", null);
        assertTrue(p1.equals(p2));
    }

    @Test
    public void equals_whenOneValueNull_shouldBeFalse() {
        ParamModel p1 = createParam("name", null);
        ParamModel p2 = createParam("name", "notNull");
        assertFalse(p1.equals(p2));
    }

    // -----------------------------------------------------------------------
    //  hashCode() – contract with equals
    // -----------------------------------------------------------------------
    @Test
    public void hashCode_equalObjects_shouldProduceSameHash() {
        ParamModel p1 = createParam("hashName", "hashValue");
        ParamModel p2 = createParam("hashName", "hashValue");
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void hashCode_differentObjects_shouldPreferablyDiffer() {
        ParamModel p1 = createParam("nameA", "valueA");
        ParamModel p2 = createParam("nameB", "valueB");
        // Not a strict requirement, but a good sanity check
        assertNotEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void hashCode_consistencyAcrossCalls() {
        ParamModel p = createParam("consistent", "value");
        int first = p.hashCode();
        int second = p.hashCode();
        assertEquals(first, second);
    }

    // -----------------------------------------------------------------------
    //  Integration test: duplicate + mirror + equals
    // -----------------------------------------------------------------------
    @Test
    public void duplicate_thenMirror_shouldYieldEqualObject() {
        ParamModel original = createParam("dupName", "dupValue");
        // Model.duplicate creates a shallow copy via makeNewInstance and mirror
        Model duplicated = Model.duplicate(original);
        assertTrue(duplicated instanceof ParamModel);
        ParamModel copy = (ParamModel) duplicated;

        // After duplication, copy should be equal to original
        assertEquals(original, copy);
        // Changing the copy's value must break equality
        copy.setValue("changed");
        assertNotEquals(original, copy);
    }
}
