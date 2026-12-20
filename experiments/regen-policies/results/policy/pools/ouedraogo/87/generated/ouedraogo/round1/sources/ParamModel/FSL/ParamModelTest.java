package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        assertNull(pm.getValue());

        pm.setValue("alpha");
        assertEquals("alpha", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());

        pm.setValue("");
        assertEquals("", pm.getValue());
    }

    @Test
    public void testEqualsAndHashCode_SameValues() {
        ParamModel p1 = new ParamModel();
        p1.setName("param");
        p1.setValue("value");

        ParamModel p2 = new ParamModel();
        p2.setName("param");
        p2.setValue("value");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // transitive
        ParamModel p3 = new ParamModel();
        p3.setName("param");
        p3.setValue("value");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p3));
        assertTrue(p1.equals(p3));

        // hashCode consistency
        assertEquals(p1.hashCode(), p2.hashCode());
        assertEquals(p1.hashCode(), p3.hashCode());
    }

    @Test
    public void testEquals_DifferentName() {
        ParamModel p1 = new ParamModel();
        p1.setName("first");
        p1.setValue("value");

        ParamModel p2 = new ParamModel();
        p2.setName("second");
        p2.setValue("value");

        assertFalse(p1.equals(p2));
        assertFalse(p2.equals(p1));
    }

    @Test
    public void testEquals_DifferentValue() {
        ParamModel p1 = new ParamModel();
        p1.setName("param");
        p1.setValue("v1");

        ParamModel p2 = new ParamModel();
        p2.setName("param");
        p2.setValue("v2");

        assertFalse(p1.equals(p2));
        assertFalse(p2.equals(p1));
    }

    @Test
    public void testEquals_NullValueBoth() {
        ParamModel p1 = new ParamModel();
        p1.setName("param");
        p1.setValue(null);

        ParamModel p2 = new ParamModel();
        p2.setName("param");
        p2.setValue(null);

        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void testEquals_NullOtherObject() {
        ParamModel p = new ParamModel();
        p.setName("param");
        p.setValue("value");
        assertFalse(p.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        ParamModel p = new ParamModel();
        p.setName("param");
        p.setValue("value");

        NamedModel other = new NamedModel(); // plain NamedModel, not a ParamModel
        other.setName("param");

        assertFalse(p.equals(other));
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        // Build a source ParamModel with a variety of fields
        ParamModel source = new ParamModel();
        source.setName("original");
        source.setValue("originalValue");
        source.setTag("tagValue");
        source.setLineNumber(42);
        source.addText("some body text");
        source.addSubModel(new NamedModel()); // add a dummy sub‑model

        // Use the public duplicate method which internally creates a new instance
        // via makeNewInstance() and then calls mirror().
        Model copyModel = Model.duplicate(source);
        assertTrue(copyModel instanceof ParamModel);
        ParamModel copy = (ParamModel) copyModel;

        // Verify that all fields that are part of ParamModel and its super‑classes
        // have been copied correctly.
        assertEquals(source.getName(), copy.getName());
        assertEquals(source.getValue(), copy.getValue());
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.getBodyText(), copy.getBodyText());
        assertEquals(source.getSubModels().size(), copy.getSubModels().size());
        // The sub‑model itself is not deep‑cloned by mirror (the contract of mirror
        // in Model is shallow), so we only check reference equality.
        assertSame(source.getSubModels().get(0), copy.getSubModels().get(0));
    }

    @Test
    public void testHashCode_ChangesWhenValueChanges() {
        ParamModel p = new ParamModel();
        p.setName("param");
        p.setValue("first");
        int hash1 = p.hashCode();

        p.setValue("second");
        int hash2 = p.hashCode();

        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        ParamModel original = new ParamModel();
        original.setName("orig");
        original.setValue("val");

        // duplicate uses makeNewInstance internally
        Model duplicate = Model.duplicate(original);
        assertNotSame(original, duplicate);
        assertTrue(duplicate instanceof ParamModel);
        ParamModel copy = (ParamModel) duplicate;

        // The copy should be equal in terms of logical state
        assertEquals(original, copy);
        // But they must be different instances
        assertNotSame(original, copy);
    }
}
