package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IncludeModelTest {

    /** Helper to create a fully‑populated IncludeModel */
    private IncludeModel createPopulatedModel() {
        IncludeModel im = new IncludeModel();
        im.setOptional("true");
        im.setFile("someFile.xml");
        im.setUrl("http://example.com/config");
        im.setResource("classpath:myResource");
        im.setTag("include");
        im.setLineNumber(42);
        im.addText("some body text");
        return im;
    }

    @Test
    public void testGettersAndSetters() {
        IncludeModel im = new IncludeModel();

        // optional
        assertNull(im.getOptional());
        im.setOptional("yes");
        assertEquals("yes", im.getOptional());

        // file
        assertNull(im.getFile());
        im.setFile("test.xml");
        assertEquals("test.xml", im.getFile());

        // url
        assertNull(im.getUrl());
        im.setUrl("http://localhost");
        assertEquals("http://localhost", im.getUrl());

        // resource
        assertNull(im.getResource());
        im.setResource("classpath:resource");
        assertEquals("classpath:resource", im.getResource());

        // tag
        assertNull(im.getTag());
        im.setTag("myTag");
        assertEquals("myTag", im.getTag());

        // line number
        assertEquals(0, im.getLineNumber());
        im.setLineNumber(123);
        assertEquals(123, im.getLineNumber());

        // body text
        assertEquals("", im.getBodyText());
        im.addText("first");
        im.addText(" second");
        assertEquals("first second", im.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        IncludeModel parent = new IncludeModel();
        Model child1 = new Model();
        Model child2 = new Model();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        assertThat(parent.getSubModels(), hasSize(1));
        assertSame(child1, parent.getSubModels().get(0));

        parent.addSubModel(child2);
        assertThat(parent.getSubModels(), hasSize(2));
        assertSame(child2, parent.getSubModels().get(1));
    }

    @Test
    public void testMarkingAndStateFlags() {
        IncludeModel im = new IncludeModel();

        // initial state
        assertFalse(im.isSkipped());
        assertFalse(im.isHandled());
        assertTrue(im.isUnhandled());

        // mark as handled
        im.markAsHandled();
        assertTrue(im.isHandled());
        assertFalse(im.isUnhandled());

        // mark as skipped (non‑deep)
        im.markAsSkipped();
        assertTrue(im.isSkipped());
        // isHandled remains true because skip does not clear handled flag
        assertTrue(im.isHandled());

        // deep mark as skipped with a sub‑model
        IncludeModel parent = new IncludeModel();
        Model child = new Model();
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IncludeModel original = createPopulatedModel();

        Model dup = Model.duplicate(original);
        assertNotNull(dup);
        assertTrue(dup instanceof IncludeModel);
        IncludeModel copy = (IncludeModel) dup;

        // The copy should be equal (according to Model.equals) but not the same reference
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Changing the original must not affect the copy
        original.setOptional("changed");
        assertNotEquals(original.getOptional(), copy.getOptional());

        // Changing the copy must not affect the original
        copy.setFile("otherFile.xml");
        assertNotEquals(original.getFile(), copy.getFile());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        IncludeModel a = createPopulatedModel();
        IncludeModel b = createPopulatedModel();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one field and ensure inequality
        b.setTag("differentTag");
        assertNotEquals(a, b);
    }

    @Test
    public void testIdStringAndToString() {
        IncludeModel im = new IncludeModel();
        im.setTag("testTag");
        im.setLineNumber(7);

        String id = im.idString();
        assertNotNull(id);
        // idString typically contains class name and line number; check both parts are present
        assertThat(id, containsString(IncludeModel.class.getSimpleName()));
        assertThat(id, containsString("7"));

        String str = im.toString();
        assertNotNull(str);
        // toString should contain the tag if set
        assertThat(str, containsString("testTag"));
    }

    @Test
    public void testNullHandlingInInheritedSetters() {
        IncludeModel im = new IncludeModel();

        // Setting null should be allowed and retrieved as null
        im.setOptional(null);
        im.setFile(null);
        im.setUrl(null);
        im.setResource(null);
        im.setTag(null);
        im.setLineNumber(0); // resetting to default

        assertNull(im.getOptional());
        assertNull(im.getFile());
        assertNull(im.getUrl());
        assertNull(im.getResource());
        assertNull(im.getTag());
        assertEquals(0, im.getLineNumber());
    }
}
