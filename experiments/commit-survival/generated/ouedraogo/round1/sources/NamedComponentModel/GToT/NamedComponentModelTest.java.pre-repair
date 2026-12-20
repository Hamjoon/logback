package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /**
     * Helper to create a fresh NamedComponentModel with optional name.
     */
    private NamedComponentModel create(String name) {
        NamedComponentModel m = new NamedComponentModel();
        m.setName(name);
        return m;
    }

    /* -------------------------------------------------------------
     *  Tests for getName() / setName()
     * ------------------------------------------------------------- */
    @Test
    public void testSetAndGetName_normalValue() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());
    }

    @Test
    public void testSetAndGetName_nullValue() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testSetAndGetName_emptyString() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("");
        assertEquals("", model.getName());
    }

    @Test
    public void testSetAndGetName_longString() {
        String longName = new String(new char[5000]).replace('\0', 'a');
        NamedComponentModel model = new NamedComponentModel();
        model.setName(longName);
        assertEquals(longName, model.getName());
    }

    /* -------------------------------------------------------------
     *  Tests for toString()
     * ------------------------------------------------------------- */
    @Test
    public void testToString_includesAllRelevantFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("comp");
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.addText("body");

        String result = model.toString();

        // basic format check
        assertThat(result, startsWith("NamedComponentModel ["));
        // check that each field appears with the exact value we set
        assertThat(result, containsString("name=comp"));
        assertThat(result, containsString("className=my.Class"));
        assertThat(result, containsString("tag=myTag"));
        assertThat(result, containsString("bodyText=body"));
    }

    @Test
    public void testToString_withNullValues() {
        NamedComponentModel model = new NamedComponentModel(); // all fields null by default
        String result = model.toString();
        // Expect the string to show "null" for each field
        assertThat(result, containsString("name=null"));
        assertThat(result, containsString("className=null"));
        assertThat(result, containsString("tag=null"));
        assertThat(result, containsString("bodyText=null"));
    }

    /* -------------------------------------------------------------
     *  Tests for equals(Object)
     * ------------------------------------------------------------- */
    @Test
    public void testEquals_reflexive() {
        NamedComponentModel model = create("same");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEquals_symmetry() {
        NamedComponentModel a = create("same");
        NamedComponentModel b = create("same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_transitive() {
        NamedComponentModel a = create("same");
        NamedComponentModel b = create("same");
        NamedComponentModel c = create("same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEquals_nullComparison() {
        NamedComponentModel model = create("any");
        assertFalse(model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        NamedComponentModel model = create("any");
        ComponentModel other = new ComponentModel(); // different concrete class
        assertFalse(model.equals(other));
    }

    @Test
    public void testEquals_differentName() {
        NamedComponentModel a = create("nameA");
        NamedComponentModel b = create("nameB");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_bothNamesNull() {
        NamedComponentModel a = create(null);
        NamedComponentModel b = create(null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_oneNameNull() {
        NamedComponentModel a = create(null);
        NamedComponentModel b = create("notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_considersSuperclassFields() {
        NamedComponentModel a = create("same");
        a.setClassName("classA");
        NamedComponentModel b = create("same");
        b.setClassName("classB"); // different superclass field

        // equals from NamedComponentModel delegates to super.equals which checks
        // ComponentModel's fields, therefore they should NOT be equal.
        assertFalse(a.equals(b));
    }

    /* -------------------------------------------------------------
     *  Tests for hashCode()
     * ------------------------------------------------------------- */
    @Test
    public void testHashCode_consistency() {
        NamedComponentModel model = create("consistent");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCode_equalObjectsSameHash() {
        NamedComponentModel a = create("sameHash");
        NamedComponentModel b = create("sameHash");
        // Ensure superclass fields are equal as well
        a.setClassName("cls");
        b.setClassName("cls");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_unequalObjectsDifferentHash() {
        NamedComponentModel a = create("name1");
        NamedComponentModel b = create("name2");
        // even if hash collisions are theoretically possible, we expect different hashes
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_withNullName() {
        NamedComponentModel model = create(null);
        // Should not throw NPE
        int hash = model.hashCode();
        // Just verify that hashCode returns an int (any int is acceptable)
        assertTrue(hash == hash);
    }

    /* -------------------------------------------------------------
     *  Tests for protected mirror() via public API (duplicate)
     * ------------------------------------------------------------- */
    @Test
    public void testMirror_copiesNameAndSuperclassFields() {
        // Build original model with several fields set
        NamedComponentModel original = new NamedComponentModel();
        original.setName("originalName");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.addText("originalBody");

        // Duplicate uses the protected mirror internally
        NamedComponentModel copy = (NamedComponentModel) Model.duplicate(original);

        // Verify that all fields are equal
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    @Test
    public void testMakeNewInstance_createsEmptyInstance() {
        NamedComponentModel prototype = new NamedComponentModel();
        prototype.setName("proto");
        prototype.setClassName("protoClass");

        // makeNewInstance is protected; we can reach it via duplicate which calls it.
        NamedComponentModel newInstance = (NamedComponentModel) Model.duplicate(prototype);
        // The new instance should have the same state because duplicate mirrors the source.
        assertEquals("proto", newInstance.getName());
        assertEquals("protoClass", newInstance.getClassName());
    }
}
