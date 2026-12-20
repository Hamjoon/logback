package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Instantiation via the protected {@code makeNewInstance} method (via reflection).</li>
 *   <li>State manipulation inherited from {@link ComponentModel}/{@link Model}:
 *       class name, tag, line number, body text, sub‑models.</li>
 *   <li>Skip/handle flags and deep operations.</li>
 *   <li>Equality, hash‑code and {@code toString} contract.</li>
 *   <li>The static {@code Model.duplicate} utility.</li>
 *   <li>The protected {@code mirror} method (via reflection).</li>
 * </ul>
 *
 * No external mocking frameworks are used; only real objects from the
 * public API are instantiated.
 */
public class StatusListenerModelTest {

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        StatusListenerModel original = new StatusListenerModel();

        // Invoke the protected makeNewInstance()
        Object newInstance = invokeProtected(original, "makeNewInstance", new Class<?>[0]);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned instance must be a StatusListenerModel",
                newInstance instanceof StatusListenerModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    @Test
    public void testDuplicateCreatesEqualCopy() {
        StatusListenerModel src = new StatusListenerModel();
        src.setClassName("com.example.MyListener");
        src.setTag("myTag");
        src.setLineNumber(42);
        src.addText("some body text");

        // Add a sub‑model to verify deep copy semantics
        ComponentModel sub = new ComponentModel();
        sub.setClassName("sub.Class");
        src.addSubModel(sub);

        Model copy = Model.duplicate(src);

        assertNotNull("duplicate should return a non‑null object", copy);
        assertTrue("duplicate should be an instance of StatusListenerModel",
                copy instanceof StatusListenerModel);
        assertNotSame("duplicate must be a different instance", src, copy);
        assertEquals("duplicate should be equal to the source", src, copy);
        assertEquals("hashCode must be identical after duplication", src.hashCode(), copy.hashCode());

        // Verify deep copy of sub‑models
        List<Model> originalSubs = src.getSubModels();
        List<Model> copySubs = ((StatusListenerModel) copy).getSubModels();
        assertEquals("Sub‑model list size must be preserved", originalSubs.size(), copySubs.size());
        assertNotSame("Sub‑model list must be a different list object",
                originalSubs, copySubs);
        assertEquals("Sub‑model element must be equal", originalSubs.get(0), copySubs.get(0));
    }

    @Test
    public void testSetAndGetInheritedProperties() {
        StatusListenerModel model = new StatusListenerModel();

        // Class name
        model.setClassName("org.sample.Listener");
        assertEquals("org.sample.Listener", model.getClassName());

        // Tag
        model.setTag("listenerTag");
        assertEquals("listenerTag", model.getTag());

        // Line number
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // Body text handling
        model.addText("first part");
        model.addText(" second part");
        assertEquals("first part second part", model.getBodyText());

        // Sub‑model handling
        ComponentModel child = new ComponentModel();
        child.setClassName("child.Class");
        model.addSubModel(child);

        List<Model> subs = model.getSubModels();
        assertEquals(1, subs.size());
        assertSame("The stored sub‑model must be the same instance added", child, subs.get(0));
    }

    @Test
    public void testSkipAndDeepSkipBehaviour() {
        StatusListenerModel parent = new StatusListenerModel();
        ComponentModel child1 = new ComponentModel();
        ComponentModel child2 = new ComponentModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Initially none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // Mark only the parent as skipped
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // Deep skip should propagate to children
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testHandleFlags() {
        StatusListenerModel model = new StatusListenerModel();

        // Default state: not handled, considered unhandled
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StatusListenerModel a = new StatusListenerModel();
        a.setClassName("A");
        a.setTag("tagA");
        a.setLineNumber(1);
        a.addText("body");

        StatusListenerModel b = new StatusListenerModel();
        b.setClassName("A");
        b.setTag("tagA");
        b.setLineNumber(1);
        b.addText("body");

        // Both objects have identical state
        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        b.setLineNumber(2);
        assertNotEquals("Objects with different state must not be equal", a, b);
    }

    @Test
    public void testToStringContainsClassNameAndTag() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("my.Listener");
        model.setTag("myTag");

        String representation = model.toString();

        // The exact format is implementation dependent, but we expect the class name and tag to appear.
        assertThat(representation, containsString("my.Listener"));
        assertThat(representation, containsString("myTag"));
    }

    @Test
    public void testMirrorCopiesAllRelevantState() throws Exception {
        StatusListenerModel source = new StatusListenerModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(10);
        source.addText("source body");

        ComponentModel sub = new ComponentModel();
        sub.setClassName("sub.Class");
        source.addSubModel(sub);

        StatusListenerModel target = new StatusListenerModel();
        // Ensure target starts with different values
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("target body");

        // Invoke protected mirror()
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        // Verify that all mutable fields have been copied
        assertEquals("Class name must be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());

        // Sub‑models list must be mirrored (deep copy)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Sub‑model count must be mirrored", sourceSubs.size(), targetSubs.size());
        assertEquals("Sub‑model content must be mirrored",
                sourceSubs.get(0).getClassName(),
                targetSubs.get(0).getClassName());
    }
}
