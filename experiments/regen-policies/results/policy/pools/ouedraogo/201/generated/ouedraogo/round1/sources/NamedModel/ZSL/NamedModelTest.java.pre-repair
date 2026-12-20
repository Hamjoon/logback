package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link NamedModel}
     * that is not the same object as the caller and has default state.
     */
    @Test
    public void testMakeNewInstance() {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("some text");

        NamedModel newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame(original, newInstance);
        // New instance should have default values (null name, null tag, line number 0, no body text)
        assertNull(newInstance.getName());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
        assertEquals("", newInstance.getBodyText());
    }

    /**
     * Verify that {@code setName}/{@code getName} work as simple getters/setters.
     */
    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        assertNull(model.getName());

        model.setName("myModel");
        assertEquals("myModel", model.getName());

        model.setName(null);
        assertNull(model.getName());
    }

    /**
     * Verify that {@code mirror(Model)} copies both the fields defined in {@link NamedModel}
     * and the fields defined in its superclass {@link Model}.
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        // Prepare source model with a rich state
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("body text");
        source.markAsHandled(); // set handled flag
        source.markAsSkipped(); // set skipped flag

        // Add a sub‑model to verify collection copying
        Model sub = new Model();
        sub.setTag("subTag");
        source.addSubModel(sub);

        // Prepare target model with different initial state
        NamedModel target = new NamedModel();
        target.setName("different");
        target.setTag("differentTag");
        target.setLineNumber(0);
        target.addText("different text");
        target.markAsSkipped(); // will be overwritten
        // target has no sub‑models initially

        // Perform mirroring
        target.mirror(source);

        // Verify that NamedModel specific field is copied
        assertEquals("sourceName", target.getName());

        // Verify that superclass fields are copied
        assertEquals("sourceTag", target.getTag());
        assertEquals(123, target.getLineNumber());
        assertEquals("body text", target.getBodyText());
        assertTrue(target.isHandled());
        assertTrue(target.isSkipped());

        // Verify sub‑model list is copied (size and content)
        assertEquals(1, target.getSubModels().size());
        Model copiedSub = target.getSubModels().get(0);
        assertEquals("subTag", copiedSub.getTag());
        // The sub‑model should be the same instance because Model does not clone its content
        assertSame(sub, copiedSub);
    }

    /**
     * Verify contract of {@code equals(Object)} and {@code hashCode()}.
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedModel a = new NamedModel();
        a.setName("alpha");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        NamedModel b = new NamedModel();
        b.setName("alpha");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        NamedModel c = new NamedModel();
        c.setName("alpha");
        c.setTag("tag");
        c.setLineNumber(1);
        c.addText("text");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hash codes for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // Different name should make objects unequal
        NamedModel diffName = new NamedModel();
        diffName.setName("beta");
        diffName.setTag("tag");
        diffName.setLineNumber(1);
        diffName.addText("text");
        assertFalse(a.equals(diffName));

        // Different superclass field (tag) should make objects unequal
        NamedModel diffTag = new NamedModel();
        diffTag.setName("alpha");
        diffTag.setTag("differentTag");
        diffTag.setLineNumber(1);
        diffTag.addText("text");
        assertFalse(a.equals(diffTag));

        // Null comparison
        assertFalse(a.equals(null));

        // Different class comparison
        Model plainModel = new Model();
        plainModel.setTag("tag");
        plainModel.setLineNumber(1);
        plainModel.addText("text");
        // Note: plainModel does not implement INamedModel, so equality must be false
        assertFalse(a.equals(plainModel));
    }

    /**
     * Verify that {@code duplicate(Model)} creates a deep copy that is
     * equal to the original but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        NamedModel original = new NamedModel();
        original.setName("dupName");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("dup body");
        original.markAsHandled();

        Model copy = Model.duplicate(original);

        // The copy should be a NamedModel
        assertTrue(copy instanceof NamedModel);
        NamedModel copyNamed = (NamedModel) copy;

        // Equality should hold
        assertEquals(original, copyNamed);
        assertEquals(original.hashCode(), copyNamed.hashCode());

        // Instances must be distinct
        assertNotSame(original, copyNamed);
    }
}
