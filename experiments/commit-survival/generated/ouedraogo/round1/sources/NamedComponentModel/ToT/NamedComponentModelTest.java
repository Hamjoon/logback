package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /*** Helper to populate a model with some super‑class state ***/
    private void populateSuperFields(ComponentModel model) {
        model.setClassName("com.example.Foo");
        model.setTag("fooTag");
        model.addText("some body text");
        model.setLineNumber(42);
    }

    @Test
    public void testMakeNewInstanceCreatesSeparateInstance() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.addText("originalBody");

        NamedComponentModel copy = original.makeNewInstance();

        // should be a fresh instance, not the same reference
        assertNotSame(original, copy);

        // fields should be default (null) because makeNewInstance only creates a new empty object
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertNull(copy.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperFields() {
        // source model with full state
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        populateSuperFields(source);

        // target model with different initial state
        NamedComponentModel target = new NamedComponentModel();
        target.setName("targetName");
        target.setClassName("targetClass");
        target.setTag("targetTag");
        target.addText("targetBody");

        // perform mirroring
        target.mirror(source);

        // verify that every field matches the source
        assertEquals("sourceName", target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testGetSetNameNormalAndEdgeCases() {
        NamedComponentModel model = new NamedComponentModel();

        // normal name
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());

        // empty string
        model.setName("");
        assertEquals("", model.getName());

        // null name
        model.setName(null);
        assertNull(model.getName());

        // Unicode / special characters
        String special = "Ñøßê∂ƒ©";
        model.setName(special);
        assertEquals(special, model.getName());
    }

    @Test
    public void testToStringContainsAllRelevantInformation() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.addText("myBody");

        String result = model.toString();

        // The toString implementation is deterministic, check the exact format
        assertThat(result, startsWith("NamedComponentModel [name=myName"));
        assertThat(result, containsString("className=my.Class"));
        assertThat(result, containsString("tag=myTag"));
        assertThat(result, containsString("bodyText=myBody"));
        assertThat(result, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();

        // both empty => equal
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different name
        a.setName("A");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // make names equal again
        b.setName("A");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // change a super‑class field (className) – should affect equality because ComponentModel.equals uses it
        a.setClassName("cls");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        b.setClassName("cls");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // compare with null and other type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        NamedComponentModel x = new NamedComponentModel();
        NamedComponentModel y = new NamedComponentModel();
        NamedComponentModel z = new NamedComponentModel();

        x.setName("same");
        y.setName("same");
        z.setName("same");

        // reflexive
        assertTrue(x.equals(x));

        // symmetric
        assertTrue(x.equals(y));
        assertTrue(y.equals(x));

        // transitive
        assertTrue(y.equals(z));
        assertTrue(x.equals(z));
    }

    @Test
    public void testHashCodeUnchangedWhenMutatingIrrelevantFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("hashTest");
        int originalHash = model.hashCode();

        // mutate a field that does NOT participate in hashCode (e.g., tag)
        model.setTag("newTag");
        assertEquals(originalHash, model.hashCode());

        // mutate a field that participates (name) – hash must change
        model.setName("different");
        assertNotEquals(originalHash, model.hashCode());
    }
}
