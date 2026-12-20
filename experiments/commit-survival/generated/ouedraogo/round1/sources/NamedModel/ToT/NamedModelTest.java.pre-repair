package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /* -------------------------------------------------------------
     *  Basic getters / setters
     * ------------------------------------------------------------- */
    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();

        // default is null
        assertNull(model.getName());

        // set a regular name
        model.setName("myModel");
        assertEquals("myModel", model.getName());

        // set empty string
        model.setName("");
        assertEquals("", model.getName());

        // set null again
        model.setName(null);
        assertNull(model.getName());
    }

    /* -------------------------------------------------------------
     *  makeNewInstance – must create a fresh NamedModel
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesFreshInstance() {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tag");
        original.setLineNumber(42);
        original.addText("some text");

        NamedModel copy = original.makeNewInstance();

        // must be a different object
        assertNotSame(original, copy);

        // fields inherited from Model should be default (null / 0)
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertNull(copy.getBodyText());

        // named field must be default (null) – makeNewInstance does not copy state
        assertNull(copy.getName());
    }

    /* -------------------------------------------------------------
     *  mirror – copies state from another NamedModel (including super)
     * ------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        // source model with a full set of data
        NamedModel source = new NamedModel();
        source.setName("source");
        source.setTag("sourceTag");
        source.setLineNumber(100);
        source.addText("body text");
        source.addSubModel(new NamedModel()); // sub‑model just to ensure list is non‑empty

        // target model with different initial values
        NamedModel target = new NamedModel();
        target.setName("target");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("old text");

        // perform mirror
        target.mirror(source);

        // verify that NamedModel specific field is copied
        assertEquals("source", target.getName());

        // verify that fields defined in Model are also copied
        assertEquals("sourceTag", target.getTag());
        assertEquals(100, target.getLineNumber());
        assertEquals("body text", target.getBodyText());

        // the sub‑model list should now be equal (same size, same content type)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertThat(target.getSubModels(), containsInAnyOrder(source.getSubModels().toArray()));
    }

    /* -------------------------------------------------------------
     *  equals – contract verification
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsReflexiveAndSymmetric() {
        NamedModel a = new NamedModel();
        a.setName("model");
        a.setTag("tag");
        a.setLineNumber(5);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        NamedModel b = new NamedModel();
        b.setName("model");
        b.setTag("tag");
        b.setLineNumber(5);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("model");

        assertFalse(model.equals(null));
        assertFalse(model.equals("a string"));
    }

    @Test
    public void testEqualsDifferentName() {
        NamedModel a = new NamedModel();
        a.setName("modelA");

        NamedModel b = new NamedModel();
        b.setName("modelB");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentSuperState() {
        NamedModel a = new NamedModel();
        a.setName("model");
        a.setTag("tagA");

        NamedModel b = new NamedModel();
        b.setName("model");
        b.setTag("tagB");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithNullNames() {
        NamedModel a = new NamedModel(); // name == null
        NamedModel b = new NamedModel(); // name == null
        a.setTag("sameTag");
        b.setTag("sameTag");

        assertTrue(a.equals(b));
    }

    /* -------------------------------------------------------------
     *  hashCode – consistency with equals
     * ------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedModel a = new NamedModel();
        a.setName("model");
        a.setTag("tag");
        a.setLineNumber(7);

        NamedModel b = new NamedModel();
        b.setName("model");
        b.setTag("tag");
        b.setLineNumber(7);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenStateDiffers() {
        NamedModel a = new NamedModel();
        a.setName("modelA");
        a.setTag("tag");

        NamedModel b = new NamedModel();
        b.setName("modelB");
        b.setTag("tag");

        // they are not equal, hash codes should differ (not a strict requirement,
        // but highly likely with the current implementation)
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------------------
     *  toString – basic sanity (delegated to Model, but ensure no NPE)
     * ------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrow() {
        NamedModel model = new NamedModel();
        model.setName("demo");
        // just verify that a string is returned and it contains the name
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, containsString("demo"));
    }
}
