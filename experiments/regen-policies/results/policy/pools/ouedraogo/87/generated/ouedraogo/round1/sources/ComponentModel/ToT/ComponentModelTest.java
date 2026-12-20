package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /*** Helper to create a fully‑populated ComponentModel ***/
    private ComponentModel createPopulatedModel() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setLineNumber(42);
        cm.setClassName("com.example.MyClass");
        cm.addText("some body text");
        // add a dummy sub‑model to test that sub‑models are also mirrored
        Model sub = new Model(); // Model is concrete
        sub.setTag("subTag");
        cm.addSubModel(sub);
        return cm;
    }

    @Test
    public void testMakeNewInstanceCreatesSeparateInstance() {
        ComponentModel original = new ComponentModel();
        original.setClassName("original.Class");
        original.setTag("origTag");

        ComponentModel copy = original.makeNewInstance();

        // New instance must be of the same concrete type but not the same reference
        assertNotSame(original, copy);
        assertTrue(copy instanceof ComponentModel);

        // Fields should be at their defaults (null / 0) – makeNewInstance does not copy state
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        ComponentModel source = createPopulatedModel();

        ComponentModel target = new ComponentModel();
        // populate target with different values to ensure they are overwritten
        target.setClassName("different.Class");
        target.setTag("differentTag");
        target.setLineNumber(99);
        target.addText("different body");
        target.addSubModel(new Model());

        // mirror is protected; the test class is in the same package, so we can call it directly
        target.mirror(source);

        // verify super‑class fields are copied
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // verify sub‑models are copied (list size and content)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertEquals(source.getSubModels().get(0).getTag(),
                     target.getSubModels().get(0).getTag());

        // verify ComponentModel specific field
        assertEquals(source.getClassName(), target.getClassName());
    }

    @Test
    public void testGetSetClassNameTypicalAndEdgeCases() {
        ComponentModel cm = new ComponentModel();

        // typical value
        cm.setClassName("org.example.Foo");
        assertEquals("org.example.Foo", cm.getClassName());

        // empty string
        cm.setClassName("");
        assertEquals("", cm.getClassName());

        // null value
        cm.setClassName(null);
        assertNull(cm.getClassName());
    }

    @Test
    public void testToStringContainsAllRelevantInfo() {
        ComponentModel cm = new ComponentModel();
        cm.setTag("myTag");
        cm.setClassName("com.example.MyClass");
        cm.addText("body");

        String str = cm.toString();

        // The simple class name must appear
        assertThat(str, startsWith("ComponentModel ["));

        // Verify that each field appears with the correct label
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("className=com.example.MyClass"));
        assertThat(str, containsString("bodyText=body"));
        // Ensure the string ends with a closing bracket
        assertThat(str, endsWith("]"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ComponentModel a = createPopulatedModel();
        ComponentModel b = createPopulatedModel();

        // They should be equal and therefore have the same hash code
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field that participates in equality
        b.setClassName("different.Class");
        assertNotEquals(a, b);
        // hash codes may differ (not guaranteed) but we assert they are likely different
        // to catch accidental inclusion of mutable state in hashCode
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsVariousScenarios() {
        ComponentModel base = createPopulatedModel();

        // Reflexive
        assertTrue(base.equals(base));

        // Symmetric
        ComponentModel same = createPopulatedModel();
        assertTrue(base.equals(same));
        assertTrue(same.equals(base));

        // Null comparison
        assertFalse(base.equals(null));

        // Different class
        assertFalse(base.equals(new Model()));

        // Different className only
        ComponentModel diffClassName = createPopulatedModel();
        diffClassName.setClassName("different.Class");
        assertFalse(base.equals(diffClassName));

        // Different super‑class field (tag)
        ComponentModel diffTag = createPopulatedModel();
        diffTag.setTag("otherTag");
        assertFalse(base.equals(diffTag));

        // Different body text
        ComponentModel diffBody = createPopulatedModel();
        diffBody.addText("other body");
        assertFalse(base.equals(diffBody));
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ComponentModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);
        assertNotSame(original, duplicate);
        assertTrue(duplicate instanceof ComponentModel);
        ComponentModel copy = (ComponentModel) duplicate;

        // All fields should be equal
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getClassName(), copy.getClassName());

        // Sub‑models list should be a different list instance but contain equal elements
        assertNotSame(original.getSubModels(), copy.getSubModels());
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        if (!original.getSubModels().isEmpty()) {
            assertEquals(original.getSubModels().get(0).getTag(),
                         copy.getSubModels().get(0).getTag());
        }
    }

    @Test
    public void testMarkAndSkipFlagsDoNotInfluenceEqualityOrHashCode() {
        ComponentModel a = createPopulatedModel();
        ComponentModel b = createPopulatedModel();

        // Initially equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Mark one as skipped
        a.markAsSkipped();
        assertTrue(a.isSkipped());
        assertFalse(b.isSkipped());

        // Equality should still be based on content, not on skip flag
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Same after handling flag
        a.markAsHandled();
        assertTrue(a.isHandled());
        assertFalse(b.isHandled());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
