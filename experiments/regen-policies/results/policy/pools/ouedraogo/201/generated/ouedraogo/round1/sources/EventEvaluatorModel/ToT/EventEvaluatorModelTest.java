package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object construction via the overridden {@code makeNewInstance()}.</li>
 *   <li>All inherited mutable properties (name, className, tag, lineNumber, body text, sub‑models).</li>
 *   <li>Behaviour of {@code duplicate}, {@code mirror}, {@code markAsSkipped},
 *       {@code markAsHandled} and the related query methods.</li>
 *   <li>Correct implementation of {@code equals} and {@code hashCode} for deep copies.</li>
 *   <li>Edge cases such as {@code null} and empty strings.</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are instantiated through the
 * public constructors / factory methods supplied by the library.
 */
public class EventEvaluatorModelTest {

    /**
     * Helper method that creates a fully populated {@link EventEvaluatorModel}
     * instance used by several tests.
     */
    private EventEvaluatorModel createPopulatedModel() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // NamedComponentModel properties
        model.setName("myEvaluator");
        model.setClassName("com.example.Evaluator");

        // Model properties
        model.setTag("evaluatorTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // add a sub‑model
        EventEvaluatorModel sub = new EventEvaluatorModel();
        sub.setName("subEvaluator");
        model.addSubModel(sub);

        return model;
    }

    /** ------------------------------------------------------------
     *  1. Test the overridden makeNewInstance() method.
     *  ------------------------------------------------------------ */
    @Test
    public void testMakeNewInstance_returnsCorrectTypeAndDefaults() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("original");
        original.setClassName("original.Class");

        // invoke the protected method via reflection (allowed in test code)
        EventEvaluatorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertThat(copy, instanceOf(EventEvaluatorModel.class));

        // defaults – the new instance should have no state copied
        assertNull("Name should be null in fresh instance", copy.getName());
        assertNull("Class name should be null in fresh instance", copy.getClassName());
        assertNull("Tag should be null in fresh instance", copy.getTag());
        assertEquals("Line number should be 0 in fresh instance", 0, copy.getLineNumber());
        assertTrue("Body text should be empty in fresh instance", copy.getBodyText().isEmpty());
        assertTrue("Sub‑model list should be empty in fresh instance",
                   copy.getSubModels().isEmpty());
    }

    /** ------------------------------------------------------------
     *  2. Test getters and setters inherited from NamedComponentModel.
     *  ------------------------------------------------------------ */
    @Test
    public void testNameAndClassNameAccessors() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // normal values
        model.setName("testName");
        model.setClassName("test.ClassName");
        assertEquals("testName", model.getName());
        assertEquals("test.ClassName", model.getClassName());

        // edge cases: empty string and null
        model.setName("");
        model.setClassName(null);
        assertEquals("", model.getName());
        assertNull(model.getClassName());
    }

    /** ------------------------------------------------------------
     *  3. Test Model‑level properties (tag, lineNumber, body text).
     *  ------------------------------------------------------------ */
    @Test
    public void testModelProperties() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // tag
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        // line number
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // body text accumulation
        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    /** ------------------------------------------------------------
     *  4. Test sub‑model handling (addSubModel / getSubModels).
     *  ------------------------------------------------------------ */
    @Test
    public void testSubModelManagement() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child1 = new EventEvaluatorModel();
        EventEvaluatorModel child2 = new EventEvaluatorModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    /** ------------------------------------------------------------
     *  5. Test the static duplicate() method creates a deep copy.
     *  ------------------------------------------------------------ */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        EventEvaluatorModel original = createPopulatedModel();

        Model dup = Model.duplicate(original);
        assertNotSame("duplicate must return a different object", original, dup);
        assertTrue("duplicate must be an EventEvaluatorModel", dup instanceof EventEvaluatorModel);

        EventEvaluatorModel copy = (EventEvaluatorModel) dup;

        // primitive / immutable fields are equal
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // sub‑models must be deep‑copied (different instances but equal content)
        assertThat(copy.getSubModels(), hasSize(1));
        Model originalSub = original.getSubModels().get(0);
        Model copySub = copy.getSubModels().get(0);
        assertNotSame("Sub‑model must be a different instance", originalSub, copySub);
        assertEquals(originalSub, copySub);
    }

    /** ------------------------------------------------------------
     *  6. Test mirror() copies state from another model.
     *  ------------------------------------------------------------ */
    @Test
    public void testMirrorCopiesAllProperties() {
        EventEvaluatorModel source = createPopulatedModel();
        EventEvaluatorModel target = new EventEvaluatorModel();

        // mirror the source onto target
        target.mirror(source);

        // after mirroring, all observable properties must match
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // sub‑models are also mirrored (deep copy)
        assertThat(target.getSubModels(), hasSize(1));
        Model srcSub = source.getSubModels().get(0);
        Model tgtSub = target.getSubModels().get(0);
        assertNotSame(srcSub, tgtSub);
        assertEquals(srcSub, tgtSub);
    }

    /** ------------------------------------------------------------
     *  7. Test the handling / skipping flags.
     *  ------------------------------------------------------------ */
    @Test
    public void testSkipAndHandleFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // initial state – neither handled nor skipped
        assertFalse("Initially not handled", model.isHandled());
        assertFalse("Initially not skipped", model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());

        // mark as skipped (should not affect handled flag)
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());
        assertTrue("Handled flag should remain true after skipping", model.isHandled());

        // deepMarkAsSkipped should propagate to sub‑models
        EventEvaluatorModel child = new EventEvaluatorModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue("Parent should be skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("Child should also be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    /** ------------------------------------------------------------
     *  8. Verify equals() and hashCode() contract for copies.
     *  ------------------------------------------------------------ */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        EventEvaluatorModel a = createPopulatedModel();
        EventEvaluatorModel b = createPopulatedModel(); // identical content

        assertEquals("Objects with same content must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // change a property – equality must break
        a.setName("differentName");
        assertNotEquals("Objects with different content must not be equal", a, b);
    }

    /** ------------------------------------------------------------
     *  9. Verify toString() contains class‑specific information.
     *      (We only assert that it does not return null and mentions the class name.)
     *  ------------------------------------------------------------ */
    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("sample");

        String txt = model.toString();
        assertNotNull("toString must not return null", txt);
        assertThat(txt, containsString(EventEvaluatorModel.class.getSimpleName()));
        assertThat(txt, containsString("sample"));
    }
}
