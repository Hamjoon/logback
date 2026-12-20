package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeModel}.
 * The class itself does not declare any behaviour, therefore the tests
 * exercise every public (and, via reflection, protected) method inherited
 * from {@link ResourceModel} and {@link Model}.
 */
public class IncludeModelTest {

    /** Helper to create a fresh IncludeModel instance. */
    private IncludeModel newModel() {
        return new IncludeModel();
    }

    /* --------------------------------------------------------------
     *  Tests for the ResourceModel properties (optional, file, url,
     *  resource)
     * -------------------------------------------------------------- */
    @Test
    public void testOptionalProperty() {
        IncludeModel model = newModel();
        assertNull(model.getOptional());

        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setOptional(null);
        assertNull(model.getOptional());
    }

    @Test
    public void testFileProperty() {
        IncludeModel model = newModel();
        assertNull(model.getFile());

        model.setFile("config.xml");
        assertEquals("config.xml", model.getFile());
    }

    @Test
    public void testUrlProperty() {
        IncludeModel model = newModel();
        assertNull(model.getUrl());

        model.setUrl("http://example.com");
        assertEquals("http://example.com", model.getUrl());
    }

    @Test
    public void testResourceProperty() {
        IncludeModel model = newModel();
        assertNull(model.getResource());

        model.setResource("classpath:myfile");
        assertEquals("classpath:myfile", model.getResource());
    }

    /* --------------------------------------------------------------
     *  Tests for generic Model attributes (tag, line number, body text,
     *  sub‑models)
     * -------------------------------------------------------------- */
    @Test
    public void testTagAndLineNumber() {
        IncludeModel model = newModel();

        assertNull(model.getTag());
        model.setTag("include");
        assertEquals("include", model.getTag());

        assertEquals(0, model.getLineNumber());
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        IncludeModel model = newModel();
        assertNull(model.getBodyText());

        model.addText("some text");
        model.addText(" more");
        assertEquals("some text more", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        IncludeModel parent = newModel();
        IncludeModel child1 = newModel();
        IncludeModel child2 = newModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, Matchers.contains(child1, child2));
    }

    /* --------------------------------------------------------------
     *  Tests for the skipped / handled flags
     * -------------------------------------------------------------- */
    @Test
    public void testSkipAndHandleFlags() {
        IncludeModel model = newModel();

        // initially neither skipped nor handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        model.markAsHandled();
        assertTrue(model.isHandled());

        // deepMarkAsSkipped should also set the flag
        IncludeModel child = newModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------
     *  Tests for Model.clone‑like behaviour (duplicate, makeNewInstance,
     *  mirror)
     * -------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IncludeModel original = newModel();
        original.setFile("dup.xml");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("dup body");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof IncludeModel);
        IncludeModel dup = (IncludeModel) copy;

        // All visible properties must match
        assertEquals(original.getFile(), dup.getFile());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
    }

    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        IncludeModel model = newModel();

        Method makeNewInstance = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(model);

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof IncludeModel);
    }

    @Test
    public void testMirrorCopiesState() throws Exception {
        IncludeModel source = newModel();
        source.setFile("src.xml");
        source.setTag("srcTag");
        source.setLineNumber(99);
        source.addText("source text");

        IncludeModel target = newModel();

        Method mirror = Model.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(target, source);

        // After mirroring, target must reflect source's state
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    /* --------------------------------------------------------------
     *  Equality, hashCode and toString
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        IncludeModel a = newModel();
        a.setFile("eq.xml");
        a.setTag("eqTag");
        a.setLineNumber(1);
        a.addText("eq body");

        IncludeModel b = newModel();
        b.setFile("eq.xml");
        b.setTag("eqTag");
        b.setLineNumber(1);
        b.addText("eq body");

        IncludeModel c = newModel(); // different

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToStringContainsClassNameAndTag() {
        IncludeModel model = newModel();
        model.setTag("myTag");
        String str = model.toString();

        assertNotNull(str);
        // The exact format is implementation‑dependent; we only require
        // that it mentions the class name and the tag we set.
        assertThat(str, Matchers.allOf(
                Matchers.containsString(IncludeModel.class.getSimpleName()),
                Matchers.containsString("myTag")
        ));
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for unhandled/handled state transitions
     * -------------------------------------------------------------- */
    @Test
    public void testHandledStateTransitions() {
        IncludeModel model = newModel();

        // By default a model is unhandled
        assertTrue(model.isUnhandled());
        assertFalse(model.isHandled());

        model.markAsHandled();
        assertFalse(model.isUnhandled());
        assertTrue(model.isHandled());
    }

    @Test
    public void testIdStringIsStable() {
        IncludeModel model = newModel();
        model.setTag("idTag");
        model.setLineNumber(123);
        String id1 = model.idString();

        // Changing unrelated fields does not affect the id string
        model.setFile("newFile.xml");
        String id2 = model.idString();

        assertEquals(id1, id2);
    }
}
