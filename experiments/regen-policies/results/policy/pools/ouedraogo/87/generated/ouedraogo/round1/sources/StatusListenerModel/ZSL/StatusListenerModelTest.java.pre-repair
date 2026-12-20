package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests exercise:
 * <ul>
 *   <li>the overridden {@code makeNewInstance()} method</li>
 *   <li>all public API inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>behaviour of {@code equals()}, {@code hashCode()} and {@code toString()}</li>
 *   <li>state‑copying via {@code mirror(...)} and {@code duplicate(...)}</li>
 *   <li>skip/handle flags and sub‑model handling</li>
 * </ul>
 *
 * The test class lives in the same package as the class under test, which
 * gives us access to the protected methods {@code makeNewInstance()} and
 * {@code mirror(...)} without the need for reflection or subclassing.
 */
public class StatusListenerModelTest {

    @Test
    public void makeNewInstanceCreatesDistinctStatusListenerModel() {
        StatusListenerModel original = new StatusListenerModel();
        StatusListenerModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof StatusListenerModel);
    }

    @Test
    public void classNameGetterSetterWorks() {
        StatusListenerModel model = new StatusListenerModel();
        String className = "ch.qos.logback.core.status.OnConsoleStatusListener";

        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void tagGetterSetterWorks() {
        StatusListenerModel model = new StatusListenerModel();
        String tag = "statusListener";

        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void lineNumberGetterSetterWorks() {
        StatusListenerModel model = new StatusListenerModel();
        int line = 42;

        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    @Test
    public void addSubModelAndRetrieveWorks() {
        StatusListenerModel parent = new StatusListenerModel();
        Model child = new Model(); // Model is concrete and can be instantiated directly
        parent.addSubModel(child);

        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(1));
        assertSame(child, subModels.get(0));
    }

    @Test
    public void addTextAndBodyTextWorks() {
        StatusListenerModel model = new StatusListenerModel();
        String part1 = "first part ";
        String part2 = "second part";

        model.addText(part1);
        model.addText(part2);

        assertEquals(part1 + part2, model.getBodyText());
    }

    @Test
    public void skipFlagsBehaviour() {
        StatusListenerModel model = new StatusListenerModel();

        // default state
        assertFalse(model.isSkipped());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void deepSkipPropagatesToSubModels() {
        StatusListenerModel parent = new StatusListenerModel();
        Model child = new Model();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void handledFlagsBehaviour() {
        StatusListenerModel model = new StatusListenerModel();

        // initial state
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void duplicateCreatesEqualButDistinctCopy() {
        StatusListenerModel original = new StatusListenerModel();
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("body");

        Model duplicate = Model.duplicate(original);

        assertNotSame(original, duplicate);
        assertTrue(original.equals(duplicate));
        assertTrue(duplicate.equals(original));
        assertEquals(original.hashCode(), duplicate.hashCode());

        // verify that mutable fields are indeed copied
        assertEquals(original.getClassName(), duplicate.getClassName());
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());
    }

    @Test
    public void mirrorCopiesAllRelevantState() {
        StatusListenerModel source = new StatusListenerModel();
        source.setClassName("sourceClass");
        source.setTag("srcTag");
        source.setLineNumber(123);
        source.addText("source body");
        source.markAsHandled();

        // also give it a sub‑model to ensure deep copy via mirror
        Model sub = new Model();
        sub.setClassName("subClass");
        source.addSubModel(sub);

        StatusListenerModel target = new StatusListenerModel();

        // mirror is protected but visible because test class is in the same package
        target.mirror(source);

        // basic fields
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isHandled(), target.isHandled());

        // sub‑model list must contain a copy (mirror does shallow copy of list elements)
        List<Model> targetSubs = target.getSubModels();
        assertThat(targetSubs, hasSize(1));
        Model mirroredSub = targetSubs.get(0);
        assertEquals(sub.getClassName(), mirroredSub.getClassName());
        // The sub‑model instance itself is the same object (mirror does not clone sub‑models)
        assertSame(sub, mirroredSub);
    }

    @Test
    public void equalsAndHashCodeContract() {
        StatusListenerModel a = new StatusListenerModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        StatusListenerModel b = new StatusListenerModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        // objects with identical state must be equal and have same hash code
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – they must no longer be equal
        b.setClassName("B");
        assertNotEquals(a, b);
        // hash codes may differ – we only assert they are not *guaranteed* equal
        // (collision is allowed, but unlikely for this simple test)
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void toStringContainsClassNameAndTag() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("my.Class");
        model.setTag("myTag");

        String str = model.toString();

        // The exact format is implementation dependent, but we expect the class name and tag to be present.
        assertThat(str, allOf(containsString("my.Class"), containsString("myTag")));
    }

    @Test
    public void idStringIsStableAndReflectsClassName() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("some.ClassName");

        String id = model.idString();

        assertNotNull(id);
        // The idString implementation usually contains the simple class name; we just check it contains the provided name.
        assertThat(id, containsString("some.ClassName"));
    }
}
