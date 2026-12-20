package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /**
     * Verify the basic getter and setter for the {@code name} property.
     */
    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();

        // default is null
        assertNull(model.getName());

        // set a non‑null value
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());

        // set back to null
        model.setName(null);
        assertNull(model.getName());
    }

    /**
     * Ensure {@code toString()} contains all relevant fields.
     */
    @Test
    public void testToStringContainsAllFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.addText("some body text");

        String s = model.toString();

        // The exact format is defined in the source, we just check for the pieces.
        assertThat(s, allOf(
                containsString("name=myName"),
                containsString("className=my.Class"),
                containsString("tag=myTag"),
                containsString("bodyText=some body text")
        ));
    }

    /**
     * Verify that {@code mirror()} copies both the subclass field {@code name}
     * and the fields defined in {@link ComponentModel}.
     */
    @Test
    public void testMirrorCopiesAllFields() {
        // source model with populated fields
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.addText("source body");

        // target model initially empty
        NamedComponentModel target = new NamedComponentModel();

        // perform the mirror operation
        target.mirror(source);

        // assert that subclass field is copied
        assertEquals("sourceName", target.getName());

        // assert that superclass fields are copied
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals("source body", target.getBodyText());
    }

    /**
     * Test {@code equals()} and {@code hashCode()} for consistency across
     * various scenarios (same instance, equal content, different content,
     * null name, and different class).
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("alpha");
        a.setClassName("com.example.Alpha");
        a.setTag("tagA");
        a.addText("bodyA");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive – another instance with identical state
        NamedComponentModel b = new NamedComponentModel();
        b.setName("alpha");
        b.setClassName("com.example.Alpha");
        b.setTag("tagA");
        b.addText("bodyA");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different name
        NamedComponentModel c = new NamedComponentModel();
        c.setName("beta"); // different name
        c.setClassName("com.example.Alpha");
        c.setTag("tagA");
        c.addText("bodyA");

        assertFalse(a.equals(c));
        // hashCode may differ, but not required – we just ensure inequality
        assertNotEquals(a.hashCode(), c.hashCode());

        // Different superclass field (className)
        NamedComponentModel d = new NamedComponentModel();
        d.setName("alpha");
        d.setClassName("com.example.Different"); // different className
        d.setTag("tagA");
        d.addText("bodyA");

        assertFalse(a.equals(d));

        // Null name handling – two objects with null name but same other fields are equal
        NamedComponentModel e = new NamedComponentModel();
        e.setName(null);
        e.setClassName("com.example.Alpha");
        e.setTag("tagA");
        e.addText("bodyA");

        NamedComponentModel f = new NamedComponentModel();
        f.setName(null);
        f.setClassName("com.example.Alpha");
        f.setTag("tagA");
        f.addText("bodyA");

        assertTrue(e.equals(f));
        assertEquals(e.hashCode(), f.hashCode());

        // Comparison with different class should be false
        ComponentModel plain = new ComponentModel();
        plain.setClassName("com.example.Alpha");
        plain.setTag("tagA");
        plain.addText("bodyA");
        // plain does not implement INamedModel, equals should return false
        assertFalse(a.equals(plain));
    }

    /**
     * The {@code Model.duplicate(Model)} static method creates a new instance
     * via the protected {@code makeNewInstance()} and then mirrors the original.
     * This test confirms that the duplicated object is equal but not the same
     * reference, and that sub‑models are also duplicated.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("orig");
        original.setClassName("orig.Class");
        original.setTag("origTag");
        original.addText("orig body");

        // add a sub‑model to ensure deep copy behaviour
        ComponentModel sub = new ComponentModel();
        sub.setClassName("sub.Class");
        sub.setTag("subTag");
        sub.addText("sub body");
        original.addSubModel(sub);

        // duplicate via the static method
        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof NamedComponentModel);
        NamedComponentModel copyNamed = (NamedComponentModel) copy;

        // Verify fields are equal
        assertEquals(original.getName(), copyNamed.getName());
        assertEquals(original.getClassName(), copyNamed.getClassName());
        assertEquals(original.getTag(), copyNamed.getTag());
        assertEquals(original.getBodyText(), copyNamed.getBodyText());

        // Verify sub‑model list is duplicated (different list instance, equal content)
        assertEquals(original.getSubModels().size(), copyNamed.getSubModels().size());
        assertNotSame(original.getSubModels(), copyNamed.getSubModels());
        Model originalSub = original.getSubModels().get(0);
        Model copySub = copyNamed.getSubModels().get(0);
        assertNotSame(originalSub, copySub);
        assertEquals(originalSub, copySub);
    }

    /**
     * Directly test the protected {@code makeNewInstance()} method by using
     * reflection. The method must return a fresh {@link NamedComponentModel}
     * instance whose fields are all {@code null} / default.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        NamedComponentModel prototype = new NamedComponentModel();
        // Use reflection to access the protected method
        java.lang.reflect.Method m = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(prototype);

        assertTrue(newInstance instanceof NamedComponentModel);
        NamedComponentModel fresh = (NamedComponentModel) newInstance;

        // All fields should be at default values (null for objects)
        assertNull(fresh.getName());
        assertNull(fresh.getClassName());
        assertNull(fresh.getTag());
        assertNull(fresh.getBodyText());
        assertTrue(fresh.getSubModels().isEmpty());
    }
}
