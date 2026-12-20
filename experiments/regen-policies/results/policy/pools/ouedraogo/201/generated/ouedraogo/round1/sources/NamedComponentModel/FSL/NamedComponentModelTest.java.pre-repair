package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.INamedModel;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Unit tests for {@link NamedComponentModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code name}</li>
 *   <li>{@code toString()} format</li>
 *   <li>Equality and hash‑code contract (including superclass fields)</li>
 *   <li>Protected {@code mirror(...)} behaviour</li>
 *   <li>Protected {@code makeNewInstance()} behaviour via reflection</li>
 *   <li>Model duplication using {@link Model#duplicate(Model)}</li>
 * </ul>
 */
public class NamedComponentModelTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testGetSetName() {
        NamedComponentModel m = new NamedComponentModel();
        assertNull("initial name should be null", m.getName());

        m.setName("myComponent");
        assertEquals("myComponent", m.getName());

        m.setName(null);
        assertNull(m.getName());
    }

    @Test
    public void testToStringContainsAllRelevantFields() {
        NamedComponentModel m = new NamedComponentModel();
        m.setName("myName");
        m.setClassName("my.Class");
        m.setTag("myTag");
        m.addText("some body text");

        String s = m.toString();

        // Expected format: NamedComponentModel [name=..., className=..., tag=..., bodyText=...]
        assertThat(s, startsWith("NamedComponentModel ["));
        assertThat(s, containsString("name=myName"));
        assertThat(s, containsString("className=my.Class"));
        assertThat(s, containsString("tag=myTag"));
        assertThat(s, containsString("bodyText=some body text"));
        assertThat(s, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCode() throws Exception {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("alpha");
        a.setClassName("cls");
        a.setTag("tag");
        a.addText("text");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("alpha");
        b.setClassName("cls");
        b.setTag("tag");
        b.addText("text");

        // Reflexive, symmetric, transitive basics
        assertTrue(a.equals(a));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change name -> not equal
        b.setName("beta");
        assertFalse(a.equals(b));
        // hashCode may differ (not required but likely)
        assertNotEquals(a.hashCode(), b.hashCode());

        // Reset name, change superclass field (className) -> not equal because super.equals checks it
        b.setName("alpha");
        b.setClassName("different");
        assertFalse(a.equals(b));

        // Comparison with null / different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("a string"));
    }

    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        NamedComponentModel target = new NamedComponentModel();
        // invoke protected mirror
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        // Verify each field has been copied
        assertEquals("sourceName", target.getName());
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals("sourceBody", target.getBodyText());

        // Ensure that target is a distinct object (modifying source later does not affect target)
        source.setName("changed");
        source.setClassName("changed.Class");
        source.setTag("changedTag");
        source.addText("changedBody");

        assertEquals("sourceName", target.getName());
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals("sourceBody", target.getBodyText());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyObject() throws Exception {
        NamedComponentModel prototype = new NamedComponentModel();
        prototype.setName("proto");
        prototype.setClassName("proto.Class");
        prototype.setTag("protoTag");
        prototype.addText("protoBody");

        // invoke protected makeNewInstance
        NamedComponentModel fresh = (NamedComponentModel) invokeProtected(prototype,
                "makeNewInstance", new Class<?>[0]);

        assertNotSame(prototype, fresh);
        assertTrue(fresh instanceof NamedComponentModel);

        // All fields should be at their default (null) values
        assertNull(fresh.getName());
        assertNull(fresh.getClassName());
        assertNull(fresh.getTag());
        assertNull(fresh.getBodyText());
    }

    @Test
    public void testModelDuplicateCreatesDeepCopy() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("orig");
        original.setClassName("orig.Class");
        original.setTag("origTag");
        original.addText("origBody");

        Model copy = Model.duplicate(original);
        assertTrue(copy instanceof NamedComponentModel);
        NamedComponentModel dup = (NamedComponentModel) copy;

        // Equality should hold because all relevant fields are equal
        assertEquals(original, dup);
        assertEquals(original.hashCode(), dup.hashCode());

        // Changing original after duplication must not affect the duplicate
        original.setName("changed");
        original.setClassName("changed.Class");
        original.setTag("changedTag");
        original.addText("changedBody");

        assertEquals("orig", dup.getName());
        assertEquals("orig.Class", dup.getClassName());
        assertEquals("origTag", dup.getTag());
        assertEquals("origBody", dup.getBodyText());
    }
}
