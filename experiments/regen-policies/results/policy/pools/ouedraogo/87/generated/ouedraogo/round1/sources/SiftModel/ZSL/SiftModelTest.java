package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests exercise every public and protected API inherited from {@link Model}
 * as well as the overridden {@code makeNewInstance()} method of {@link SiftModel}.
 *
 * No external mocking frameworks are used – real {@link SiftModel} instances are
 * created and manipulated.
 */
public class SiftModelTest {

    /**
     * Helper that invokes the protected {@code makeNewInstance()} method via reflection.
     */
    private SiftModel invokeMakeNewInstance(SiftModel source) throws Exception {
        Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (SiftModel) m.invoke(source);
    }

    @Test
    public void testMakeNewInstanceCreatesFreshSiftModel() throws Exception {
        SiftModel original = new SiftModel();
        original.setTag("original");
        original.setLineNumber(42);
        original.addText("body");

        SiftModel copy = invokeMakeNewInstance(original);

        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be a SiftModel", copy instanceof SiftModel);
        // New instance should have default state (no tag, line number 0, empty body)
        assertNull("Tag should be null on fresh instance", copy.getTag());
        assertEquals("Line number should be default (0)", 0, copy.getLineNumber());
        assertEquals("Body text should be empty", "", copy.getBodyText());
        assertTrue("Sub‑model list should be empty", copy.getSubModels().isEmpty());
    }

    @Test
    public void testTagAndLineNumberSettersGetters() {
        SiftModel model = new SiftModel();
        model.setTag("myTag");
        model.setLineNumber(123);

        assertEquals("myTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddTextAndGetBodyText() {
        SiftModel model = new SiftModel();
        model.addText("Hello");
        model.addText(", world!");

        assertEquals("Hello, world!", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(child1, subs.get(0));
        assertSame(child2, subs.get(1));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SiftModel model = new SiftModel();
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped should be skipped", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedAffectsSubModels() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();
        parent.addSubModel(child);

        // shallow mark – only parent is skipped
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse("Child should NOT be skipped after shallow mark", child.isSkipped());

        // reset flags for clarity
        parent = new SiftModel();
        child = new SiftModel();
        parent.addSubModel(child);

        // deep mark – both parent and child become skipped
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testHandledStateTransitions() {
        SiftModel model = new SiftModel();
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();
        assertTrue("After markAsHandled should be handled", model.isHandled());
        assertFalse("After handling, should not be unhandled", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        SiftModel original = new SiftModel();
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("dupBody");
        SiftModel child = new SiftModel();
        child.setTag("child");
        original.addSubModel(child);

        Model dup = Model.duplicate(original);

        assertNotSame("duplicate must be a different instance", original, dup);
        assertTrue("duplicate must be an instance of SiftModel", dup instanceof SiftModel);
        SiftModel dupModel = (SiftModel) dup;

        // Equality checks (based on Model's equals implementation)
        assertEquals("Duplicate should be equal to original", original, dupModel);
        assertEquals("Hash codes should match", original.hashCode(), dupModel.hashCode());

        // Changing original must not affect duplicate
        original.setTag("changed");
        assertNotEquals("After mutation, tags differ", original.getTag(), dupModel.getTag());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        SiftModel source = new SiftModel();
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("sourceBody");
        SiftModel sub = new SiftModel();
        sub.setTag("subTag");
        source.addSubModel(sub);

        SiftModel target = new SiftModel();
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("targetBody");

        // invoke protected mirror via reflection
        try {
            Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
            mirrorMethod.setAccessible(true);
            mirrorMethod.invoke(target, source);
        } catch (Exception e) {
            fail("Reflection call to mirror failed: " + e);
        }

        // Verify that all mutable fields were copied
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // Sub‑models list should now contain the source's sub‑model (by reference)
        assertEquals(1, target.getSubModels().size());
        assertSame(sub, target.getSubModels().get(0));
    }

    @Test
    public void testIdStringAndToStringAreNonNullAndInformative() {
        SiftModel model = new SiftModel();
        model.setTag("infoTag");
        model.setLineNumber(10);
        model.addText("infoBody");

        String id = model.idString();
        assertNotNull("idString must not be null", id);
        assertThat("idString should contain class name", id, containsString(SiftModel.class.getSimpleName()));

        String str = model.toString();
        assertNotNull("toString must not be null", str);
        assertThat("toString should contain tag", str, containsString("infoTag"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        SiftModel a = new SiftModel();
        a.setTag("same");
        a.setLineNumber(5);
        a.addText("text");

        SiftModel b = new SiftModel();
        b.setTag("same");
        b.setLineNumber(5);
        b.addText("text");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – equality should break
        a.setTag("different");
        assertFalse(a.equals(b));
        // hashCodes may differ (not required but likely)
    }
}
