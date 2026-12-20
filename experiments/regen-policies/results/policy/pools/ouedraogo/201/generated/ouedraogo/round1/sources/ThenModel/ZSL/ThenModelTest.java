package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThenModelTest {

    /**
     * Helper to invoke protected methods via reflection.
     */
    private static Object invokeProtected(Method method, Object target, Object... args) throws Exception {
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    @Test
    public void testMakeNewInstanceCreatesNewThenModel() throws Exception {
        ThenModel original = new ThenModel();

        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        Object newInstance = invokeProtected(makeNewInstanceMethod, original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned instance must be a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ThenModel original = new ThenModel();
        original.setTag("testTag");
        original.setLineNumber(42);
        original.addText("some body text");
        original.markAsHandled();

        // add a sub‑model
        ThenModel sub = new ThenModel();
        sub.setTag("subTag");
        original.addSubModel(sub);

        // duplicate
        Model dupModel = Model.duplicate(original);
        assertNotNull("duplicate should not be null", dupModel);
        assertTrue("duplicate should be a ThenModel", dupModel instanceof ThenModel);
        ThenModel duplicate = (ThenModel) dupModel;

        // distinct objects
        assertNotSame("duplicate must be a different instance", original, duplicate);

        // equal according to Model.equals (we assume it checks logical equality)
        assertEquals("duplicate should be equal to original", original, duplicate);
        assertEquals("hashCode must be identical for equal objects", original.hashCode(), duplicate.hashCode());

        // verify that mutable state is copied
        assertThat(duplicate.getTag(), is("testTag"));
        assertThat(duplicate.getLineNumber(), is(42));
        assertThat(duplicate.getBodyText(), is("some body text"));
        assertTrue("duplicate should be marked as handled", duplicate.isHandled());

        // sub‑model list must be deep‑copied (different list instance)
        List<Model> originalSubs = original.getSubModels();
        List<Model> duplicateSubs = duplicate.getSubModels();
        assertNotSame("Sub‑model list must be a different object", originalSubs, duplicateSubs);
        assertEquals("Sub‑model list size must be equal", originalSubs.size(), duplicateSubs.size());
        assertEquals("Sub‑model content must be equal", originalSubs.get(0), duplicateSubs.get(0));
        assertNotSame("Sub‑model element must be a different instance", originalSubs.get(0), duplicateSubs.get(0));
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() throws Exception {
        // source model with a variety of state
        ThenModel source = new ThenModel();
        source.setTag("sourceTag");
        source.setLineNumber(100);
        source.addText("source body");
        source.markAsSkipped();
        source.addSubModel(new ThenModel());

        // target model initially empty
        ThenModel target = new ThenModel();

        // invoke protected mirror method
        Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        invokeProtected(mirrorMethod, target, source);

        // after mirroring, target must reflect source's state
        assertThat(target.getTag(), is(source.getTag()));
        assertThat(target.getLineNumber(), is(source.getLineNumber()));
        assertThat(target.getBodyText(), is(source.getBodyText()));
        assertThat(target.isSkipped(), is(source.isSkipped()));
        assertThat(target.isHandled(), is(source.isHandled()));
        assertThat(target.isUnhandled(), is(source.isUnhandled()));

        // sub‑models must be mirrored (deep copy)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Sub‑model list size after mirror", sourceSubs.size(), targetSubs.size());
        if (!sourceSubs.isEmpty()) {
            assertEquals("First sub‑model after mirror", sourceSubs.get(0), targetSubs.get(0));
            assertNotSame("Sub‑model instances must be distinct after mirror",
                    sourceSubs.get(0), targetSubs.get(0));
        }
    }

    @Test
    public void testSkipAndHandleFlags() {
        ThenModel model = new ThenModel();

        // initially neither skipped nor handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // skipped does not affect handled flags
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // deepMarkAsSkipped should behave the same for this simple model
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        ThenModel model = new ThenModel();

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextManipulation() {
        ThenModel model = new ThenModel();

        assertNull("Initially body text should be null", model.getBodyText());

        model.addText("Hello");
        assertEquals("Hello", model.getBodyText());

        model.addText(", World!");
        // Assuming addText appends (common Model behavior)
        assertEquals("Hello, World!", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test
    public void testIdStringIsNonNullAndConsistent() {
        ThenModel model = new ThenModel();
        String id1 = model.idString();
        assertNotNull("idString should never be null", id1);

        // calling again should return the same value (idString is typically stable)
        String id2 = model.idString();
        assertEquals("idString should be consistent across calls", id1, id2);
    }

    @Test
    public void testToStringDoesNotThrow() {
        ThenModel model = new ThenModel();
        model.setTag("t");
        model.setLineNumber(1);
        model.addText("text");
        // Ensure toString returns a non‑null string representation
        String str = model.toString();
        assertNotNull("toString should not return null", str);
        assertThat(str, containsString("ThenModel"));
    }
}
