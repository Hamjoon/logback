package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelTest {

    /** 
     * Verify that {@code makeNewInstance()} creates a fresh instance of the same concrete type.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() throws Exception {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        // use reflection because the method is protected in the superclass
        Method makeNewInstance = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(original);
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof SequenceNumberGeneratorModel);
        assertNotSame(original, newInstance);
    }

    /**
     * Test the getter/setter pair for the class name property inherited from {@link ComponentModel}.
     */
    @Test
    public void testClassNameProperty() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull(model.getClassName());

        String className = "ch.qos.logback.core.SequenceNumberGenerator";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    /**
     * Verify tag and line‑number handling.
     */
    @Test
    public void testTagAndLineNumber() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull(model.getTag());
        assertEquals(0, model.getLineNumber());

        model.setTag("seqGen");
        model.setLineNumber(42);

        assertEquals("seqGen", model.getTag());
        assertEquals(42, model.getLineNumber());
    }

    /**
     * Ensure body text can be added and retrieved correctly.
     */
    @Test
    public void testBodyText() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull(model.getBodyText());

        model.addText("first part");
        model.addText(" – second part");
        assertEquals("first part – second part", model.getBodyText());
    }

    /**
     * Sub‑model handling – adding and retrieving a child model.
     */
    @Test
    public void testSubModelManagement() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        ComponentModel child = new ComponentModel();

        parent.addSubModel(child);
        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(1));
        assertSame(child, subModels.get(0));
    }

    /**
     * Verify the skip/handle flags and the deep variants.
     */
    @Test
    public void testSkipAndHandleFlags() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        ComponentModel child = new ComponentModel();

        parent.addSubModel(child);

        // initially everything is unhandled and not skipped
        assertFalse(parent.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(parent.isUnhandled());

        // mark parent as handled – child remains unchanged
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(child.isHandled());

        // deep mark as skipped – both parent and child become skipped
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // regular markAsSkipped does not affect children
        ComponentModel anotherChild = new ComponentModel();
        parent.addSubModel(anotherChild);
        parent.markAsSkipped(); // only parent flag is set again
        assertTrue(parent.isSkipped());
        assertTrue(anotherChild.isSkipped() == false);
    }

    /**
     * Test {@link Model#duplicate(Model)} creates a deep copy with equal content but a different identity.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("org.example.Generator");
        original.setTag("genTag");
        original.setLineNumber(100);
        original.addText("body");

        ComponentModel child = new ComponentModel();
        child.setClassName("org.example.Child");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel copyModel = (SequenceNumberGeneratorModel) copy;

        // All public fields should be equal
        assertEquals(original.getClassName(), copyModel.getClassName());
        assertEquals(original.getTag(), copyModel.getTag());
        assertEquals(original.getLineNumber(), copyModel.getLineNumber());
        assertEquals(original.getBodyText(), copyModel.getBodyText());

        // Sub‑model list should be duplicated (size equal, but distinct elements)
        assertThat(copyModel.getSubModels(), hasSize(1));
        Model copiedChild = copyModel.getSubModels().get(0);
        assertNotSame(child, copiedChild);
        assertEquals(child.getClassName(), copiedChild.getClassName());
    }

    /**
     * Verify that {@code mirror} copies all mutable state from a source model to a target model.
     * The method is protected, so we invoke it via reflection.
     */
    @Test
    public void testMirrorCopiesState() throws Exception {
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        source.setClassName("src.Class");
        source.setTag("srcTag");
        source.setLineNumber(555);
        source.addText("source body");
        ComponentModel srcChild = new ComponentModel();
        srcChild.setClassName("src.Child");
        source.addSubModel(srcChild);

        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();

        // invoke protected mirror method
        Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // After mirroring, target should reflect source's state
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models are also mirrored (deep copy semantics are implementation‑defined;
        // we assert that a sub‑model with the same class name exists)
        assertThat(target.getSubModels(), hasSize(1));
        Model mirroredChild = target.getSubModels().get(0);
        assertEquals(srcChild.getClassName(), mirroredChild.getClassName());
    }

    /**
     * Equality and hash‑code contract: two models with identical visible state are equal,
     * and their hash codes match. Changing any property breaks equality.
     */
    @Test
    public void testEqualsAndHashCode() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        a.setClassName("X");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();
        b.setClassName("X");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one attribute – equality must break
        b.setLineNumber(2);
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /**
     * Ensure {@code toString()} never returns {@code null} and contains the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString(SequenceNumberGeneratorModel.class.getSimpleName()));
    }
}
