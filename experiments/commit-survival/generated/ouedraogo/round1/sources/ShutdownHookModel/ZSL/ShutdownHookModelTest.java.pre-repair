package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelTest {

    /**
     * Verify that {@link ShutdownHookModel#makeNewInstance()} returns a fresh
     * instance of the correct type and that it is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
        assertTrue("Returned instance must be of type ShutdownHookModel", newInstance instanceof ShutdownHookModel);
    }

    /**
     * Verify the getter / setter for the {@code className} property inherited from
     * {@link ComponentModel}.
     */
    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        String className = "com.example.MyShutdownHook";

        model.setClassName(className);
        assertEquals("Getter should return the value set by the setter", className, model.getClassName());
    }

    /**
     * Ensure that {@link ComponentModel#mirror(Model)} copies all relevant fields
     * from the source model to the target model, including tag, line number,
     * body text, class name and sub‑models.
     */
    @Test
    public void testMirrorCopiesAllProperties() {
        // Build source model with a variety of state
        ShutdownHookModel source = new ShutdownHookModel();
        source.setClassName("com.example.SourceHook");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a sub‑model
        ShutdownHookModel sub = new ShutdownHookModel();
        sub.setClassName("com.example.SubHook");
        source.addSubModel(sub);

        // Prepare target and invoke mirror
        ShutdownHookModel target = new ShutdownHookModel();
        target.mirror(source);

        // Verify simple properties
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Verify sub‑model copying (shallow copy of the reference is sufficient for this test)
        assertEquals("Sub‑model list size should be copied", source.getSubModels().size(), target.getSubModels().size());
        assertThat("Sub‑model reference should be the same as in source", target.getSubModels(), containsInAnyOrder(sub));
    }

    /**
     * The static {@link Model#duplicate(Model)} method should produce a new
     * instance that is equal to the original but not the same reference.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("com.example.DupHook");
        original.setTag("dupTag");
        original.setLineNumber(100);
        original.addText("duplicate body");

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate should not be null", duplicate);
        assertNotSame("duplicate should be a different instance", original, duplicate);
        assertTrue("duplicate should be instance of ShutdownHookModel", duplicate instanceof ShutdownHookModel);
        assertEquals("duplicate should be equal to original", original, duplicate);
    }

    /**
     * Equality and hashCode must be consistent: two models with identical
     * state should be equal and have the same hash code; altering a field must
     * break equality.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ShutdownHookModel a = new ShutdownHookModel();
        a.setClassName("com.example.EqualHook");
        a.setTag("equalTag");
        a.setLineNumber(7);
        a.addText("text");

        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("com.example.EqualHook");
        b.setTag("equalTag");
        b.setLineNumber(7);
        b.addText("text");

        // Reflexive, symmetric, transitive checks (basic)
        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Symmetric equality", b, a);
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // Change a property on b and ensure inequality
        b.setLineNumber(8);
        assertNotEquals("Objects should not be equal after state change", a, b);
        // hashCode may or may not differ, but we assert they are not guaranteed equal
    }

    /**
     * Verify that {@link Model#markAsSkipped()} and {@link Model#isSkipped()}
     * work as expected, and that the skipped flag is also duplicated.
     */
    @Test
    public void testSkipFlagPropagation() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());

        // Duplicate should preserve the skip flag
        Model copy = Model.duplicate(model);
        assertTrue("Duplicate must retain the skipped flag", copy.isSkipped());
    }

    /**
     * The {@code toString()} implementation should never return {@code null}
     * and should contain the class name for easier debugging.
     */
    @Test
    public void testToStringContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        assertThat("toString should contain the simple class name", str, containsString("ShutdownHookModel"));
    }
}
