package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link NamedComponentModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code name} (including {@code null} and empty values).</li>
 *   <li>Protected {@code makeNewInstance()} – verifies type and default state.</li>
 *   <li>Protected {@code mirror(Model)} – ensures a deep copy of all relevant fields.</li>
 *   <li>{@code toString()} – format and inclusion of inherited fields.</li>
 *   <li>{@code equals(Object)} – reflexivity, symmetry, transitivity, null handling,
 *       type checking and field‑wise comparison (both own and inherited fields).</li>
 *   <li>{@code hashCode()} – consistency with {@code equals} and stability.</li>
 * </ul>
 *
 * <p>No external libraries are used except JUnit‑4 and Hamcrest (both already imported
 * in the task description). All objects are real instances; no mocking or subclassing of
 * library abstract classes is performed, except a small test‑only subclass that merely
 * exposes the protected methods for verification.
 */
public class NamedComponentModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link NamedComponentModel}
     * publicly accessible for testing.
     */
    private static class TestableNamedComponentModel extends NamedComponentModel {
        @Override
        public NamedComponentModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  getName / setName                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNameGetterSetterTypical() {
        NamedComponentModel m = new NamedComponentModel();
        assertNull("Initial name should be null", m.getName());

        m.setName("myComponent");
        assertEquals("Getter should return the value set by setter", "myComponent", m.getName());

        // change again
        m.setName("anotherName");
        assertEquals("Setter should overwrite previous value", "anotherName", m.getName());
    }

    @Test
    public void testNameGetterSetterEdgeCases() {
        NamedComponentModel m = new NamedComponentModel();

        // empty string
        m.setName("");
        assertEquals("Empty string should be stored as‑is", "", m.getName());

        // whitespace
        m.setName("   ");
        assertEquals("Whitespace string should be stored as‑is", "   ", m.getName());

        // Unicode / special characters
        String exotic = "ñøßΔ✓";
        m.setName(exotic);
        assertEquals("Unicode characters must be preserved", exotic, m.getName());

        // null reset
        m.setName(null);
        assertNull("Setting name to null should reset it", m.getName());
    }

    /* --------------------------------------------------------------------- */
    /*  makeNewInstance (protected)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableNamedComponentModel original = new TestableNamedComponentModel();
        original.setName("original");
        original.setClassName("classA");
        original.setTag("tagA");
        original.addText("some body");

        NamedComponentModel copy = original.makeNewInstance();
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type NamedComponentModel",
                copy instanceof NamedComponentModel);

        // All fields should be at their default (null) state – the super fields are also default.
        assertNull("Name should be null in fresh instance", copy.getName());
        assertNull("className should be null in fresh instance", copy.getClassName());
        assertNull("tag should be null in fresh instance", copy.getTag());
        assertTrue("bodyText should be empty in fresh instance", copy.getBodyText() == null || copy.getBodyText().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  mirror (protected)                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with a variety of populated fields
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.addText("sourceBody");
        source.setLineNumber(42);

        // destination model with different initial values
        TestableNamedComponentModel dest = new TestableNamedComponentModel();
        dest.setName("destName");
        dest.setClassName("destClass");
        dest.setTag("destTag");
        dest.addText("destBody");
        dest.setLineNumber(7);

        // perform mirroring
        dest.mirror(source);

        // verify that every field of source has been copied
        assertEquals("Name must be mirrored", source.getName(), dest.getName());
        assertEquals("className must be mirrored", source.getClassName(), dest.getClassName());
        assertEquals("tag must be mirrored", source.getTag(), dest.getTag());
        assertEquals("bodyText must be mirrored", source.getBodyText(), dest.getBodyText());
        assertEquals("lineNumber must be mirrored", source.getLineNumber(), dest.getLineNumber());

        // sub‑models list should also be mirrored (empty list in this case, but we confirm)
        assertEquals("Sub‑model list size must match", source.getSubModels().size(), dest.getSubModels().size());
    }

    @Test
    public void testMirrorDoesNotAffectUnrelatedInstance() {
        NamedComponentModel source = new NamedComponentModel();
        source.setName("src");
        source.setClassName("cls");

        TestableNamedComponentModel dest = new TestableNamedComponentModel();
        dest.setName("dst");
        dest.setClassName("cls"); // same className to isolate name change

        dest.mirror(source);
        assertEquals("Name should be overwritten", "src", dest.getName());

        // Now change source again and ensure dest does NOT change automatically
        source.setName("srcChanged");
        assertEquals("Dest must remain unchanged after source mutation", "src", dest.getName());
    }

    /* --------------------------------------------------------------------- */
    /*  toString                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsAllFields() {
        NamedComponentModel m = new NamedComponentModel();
        m.setName("myName");
        m.setClassName("myClass");
        m.setTag("myTag");
        m.addText("myBody");

        String s = m.toString();

        // Expected format: NamedComponentModel [name=..., className=..., tag=..., bodyText=...]
        assertThat(s, startsWith("NamedComponentModel ["));
        assertThat(s, containsString("name=myName"));
        assertThat(s, containsString("className=myClass"));
        assertThat(s, containsString("tag=myTag"));
        assertThat(s, containsString("bodyText=myBody"));
        assertThat(s, endsWith("]"));
    }

    @Test
    public void testToStringHandlesNullsGracefully() {
        NamedComponentModel m = new NamedComponentModel(); // everything null
        String s = m.toString();

        assertThat(s, containsString("name=null"));
        assertThat(s, containsString("className=null"));
        assertThat(s, containsString("tag=null"));
        assertThat(s, containsString("bodyText=null"));
    }

    /* --------------------------------------------------------------------- */
    /*  equals & hashCode                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexive() {
        NamedComponentModel m = new NamedComponentModel();
        m.setName("x");
        m.setClassName("c");
        assertTrue("Object must be equal to itself", m.equals(m));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("same");
        a.setClassName("cls");
        a.setTag("tag");
        a.addText("body");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("same");
        b.setClassName("cls");
        b.setTag("tag");
        b.addText("body");

        NamedComponentModel c = new NamedComponentModel();
        c.setName("same");
        c.setClassName("cls");
        c.setTag("tag");
        c.addText("body");

        // Symmetry
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitivity
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentName() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("nameA");
        a.setClassName("cls");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("nameB");
        b.setClassName("cls");

        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsIgnoresOtherFieldsIfNameDiffers() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("same");
        a.setClassName("clsA");
        a.setTag("tagA");
        a.addText("bodyA");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("same");
        b.setClassName("clsB");
        b.setTag("tagB");
        b.addText("bodyB");

        // Since name is equal and super’s equals also checks its own fields,
        // the objects should be NOT equal because super fields differ.
        assertFalse("If super fields differ, equality must be false even when name matches", a.equals(b));
    }

    @Test
    public void testEqualsAgainstNullAndOtherClass() {
        NamedComponentModel m = new NamedComponentModel();
        m.setName("x");

        assertFalse("Comparison with null must return false", m.equals(null));
        assertFalse("Comparison with unrelated class must return false", m.equals("some string"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("hashTest");
        a.setClassName("cls");
        a.setTag("tag");
        a.addText("body");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("hashTest");
        b.setClassName("cls");
        b.setTag("tag");
        b.addText("body");

        assertTrue("Objects that are equal must have same hashCode", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenRelevantFieldChanges() {
        NamedComponentModel m = new NamedComponentModel();
        m.setName("initial");
        int hash1 = m.hashCode();

        m.setName("changed");
        int hash2 = m.hashCode();

        assertNotEquals("Changing name must affect hashCode", hash1, hash2);
    }

    @Test
    public void testEqualsConsidersSuperclassEquality() {
        // Two models with same name but different superclass fields must not be equal.
        NamedComponentModel a = new NamedComponentModel();
        a.setName("sameName");
        a.setClassName("clsA"); // super field
        a.setTag("tagA");
        a.addText("bodyA");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("sameName");
        b.setClassName("clsB"); // different super field
        b.setTag("tagA");
        b.addText("bodyA");

        // The super class (ComponentModel / Model) likely contributes to equals;
        // we assert that the two objects are not equal.
        assertFalse("Superclass differing fields must make objects unequal", a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateViaModelDoesNotAffectEquality() {
        // Using the static duplicate method from Model to create a shallow copy.
        NamedComponentModel original = new NamedComponentModel();
        original.setName("dup");
        original.setClassName("cls");
        original.setTag("tag");
        original.addText("body");

        Model duplicate = Model.duplicate(original);
        // The duplicate returns a Model; we need to cast back.
        assertTrue("Duplicate should be instance of NamedComponentModel", duplicate instanceof NamedComponentModel);
        NamedComponentModel copy = (NamedComponentModel) duplicate;

        // They should be equal and have same hash code.
        assertEquals("Duplicate should be equal to original", original, copy);
        assertEquals("Duplicate should have same hashCode", original.hashCode(), copy.hashCode());
    }

    @Test
    public void testSubModelListIsCopiedByMirror() {
        NamedComponentModel parent = new NamedComponentModel();
        NamedComponentModel child = new NamedComponentModel();
        child.setName("child");
        parent.addSubModel(child);

        TestableNamedComponentModel copy = new TestableNamedComponentModel();
        copy.mirror(parent);

        List<Model> originalSubs = parent.getSubModels();
        List<Model> copiedSubs = copy.getSubModels();

        assertEquals("Sub‑model list size must be copied", originalSubs.size(), copiedSubs.size());
        assertSame("Sub‑model instances are the same objects (shallow copy as per Model.mirror)", 
                originalSubs.get(0), copiedSubs.get(0));
    }
}
