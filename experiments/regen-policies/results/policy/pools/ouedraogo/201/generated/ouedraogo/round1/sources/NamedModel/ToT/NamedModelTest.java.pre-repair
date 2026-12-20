package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.INamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link NamedModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code name}</li>
 *   <li>Protected {@code makeNewInstance()} – exercised via a test‑only subclass</li>
 *   <li>{@code mirror(Model)} – normal copy and ClassCastException path</li>
 *   <li>{@code equals(Object)} and {@code hashCode()}</li>
 *   <li>Interaction with the {@link Model} base‑class fields (tag, lineNumber, sub‑models, body text)</li>
 *   <li>Static {@link Model#duplicate(Model)} utility</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are real instances created through
 * public constructors or factory methods that exist in the supplied API.
 */
public class NamedModelTest {

    /**
     * Simple concrete subclass that exposes the protected methods of {@link NamedModel}
     * so that they can be called from the test code.
     */
    private static class TestableNamedModel extends NamedModel {
        TestableNamedModel() {
            super();
        }

        /** expose makeNewInstance for testing */
        NamedModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        /** expose mirror for testing */
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------------------------------------------
     *  1. getName / setName
     * -------------------------------------------------------------- */
    @Test
    public void testSetNameAndGetName() {
        NamedModel nm = new NamedModel();

        // default is null
        assertNull("Initial name should be null", nm.getName());

        // regular non‑null value
        String name = "myLogger";
        nm.setName(name);
        assertEquals("Getter should return the value set by setter", name, nm.getName());

        // empty string
        nm.setName("");
        assertEquals("Empty string should be stored correctly", "", nm.getName());

        // null again
        nm.setName(null);
        assertNull("Setter should accept null", nm.getName());
    }

    /* --------------------------------------------------------------
     *  2. makeNewInstance()
     * -------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesSeparateInstance() {
        TestableNamedModel source = new TestableNamedModel();
        source.setName("source");
        source.setTag("tag");
        source.setLineNumber(42);
        source.addText("body");

        NamedModel copy = source.callMakeNewInstance();

        // a new instance must not be the same reference
        assertNotSame("makeNewInstance must return a new object", source, copy);

        // but it must be an instance of NamedModel
        assertTrue("Returned object must be a NamedModel", copy instanceof NamedModel);
    }

    /* --------------------------------------------------------------
     *  3. mirror(Model) – happy path
     * -------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // ----- source model populated with data -----
        TestableNamedModel source = new TestableNamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("sourceBody");
        Model sub = new Model();               // Model is concrete, can be instantiated
        sub.setTag("subTag");
        source.addSubModel(sub);

        // ----- target model initially empty -----
        TestableNamedModel target = new TestableNamedModel();
        target.setName("oldName");
        target.setTag("oldTag");
        target.setLineNumber(1);
        target.addText("oldBody");
        // ensure target has a different sub‑model list
        Model otherSub = new Model();
        otherSub.setTag("otherSub");
        target.addSubModel(otherSub);

        // perform the mirror operation
        target.callMirror(source);

        // verify that NamedModel‑specific field was copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());

        // verify that fields defined in the super‑class were also mirrored
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // sub‑model list should be a shallow copy (same references)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Number of sub‑models should match", sourceSubs.size(), targetSubs.size());
        assertThat("Sub‑models list should contain the same element",
                targetSubs, containsInAnyOrder(sourceSubs.toArray()));
    }

    /* --------------------------------------------------------------
     *  4. mirror(Model) – illegal argument (ClassCastException)
     * -------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testMirrorRejectsNonNamedModel() {
        TestableNamedModel target = new TestableNamedModel();
        Model plainModel = new Model(); // not a NamedModel
        target.callMirror(plainModel); // should throw ClassCastException
    }

    /* --------------------------------------------------------------
     *  5. equals() and hashCode()
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        // base properties common to both instances
        String commonTag = "commonTag";
        int commonLine = 10;
        String commonBody = "commonBody";

        // first instance
        NamedModel a = new NamedModel();
        a.setName("sameName");
        a.setTag(commonTag);
        a.setLineNumber(commonLine);
        a.addText(commonBody);

        // second instance – identical content
        NamedModel b = new NamedModel();
        b.setName("sameName");
        b.setTag(commonTag);
        b.setLineNumber(commonLine);
        b.addText(commonBody);

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));

        // transitive – create a third equal instance
        NamedModel c = new NamedModel();
        c.setName("sameName");
        c.setTag(commonTag);
        c.setLineNumber(commonLine);
        c.addText(commonBody);
        assertTrue("b should equal c", b.equals(c));
        assertTrue("a should equal c", a.equals(c));

        // hashCode contract
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
        assertEquals("Equal objects must have same hashCode", a.hashCode(), c.hashCode());

        // inequality when name differs
        NamedModel diffName = new NamedModel();
        diffName.setName("different");
        diffName.setTag(commonTag);
        diffName.setLineNumber(commonLine);
        diffName.addText(commonBody);
        assertFalse("Different name must make objects unequal", a.equals(diffName));

        // inequality when super‑class field differs (tag)
        NamedModel diffTag = new NamedModel();
        diffTag.setName("sameName");
        diffTag.setTag("otherTag");
        diffTag.setLineNumber(commonLine);
        diffTag.addText(commonBody);
        assertFalse("Different tag must make objects unequal", a.equals(diffTag));

        // comparison with null and different class
        assertFalse("Object must not be equal to null", a.equals(null));
        assertFalse("Object must not be equal to an unrelated type", a.equals("some string"));
    }

    /* --------------------------------------------------------------
     *  6. Model.duplicate() – uses mirror internally
     * -------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        NamedModel original = new NamedModel();
        original.setName("orig");
        original.setTag("tag");
        original.setLineNumber(123);
        original.addText("body");

        Model copy = Model.duplicate(original);

        // The duplicate must be a distinct object
        assertNotSame("duplicate should return a new instance", original, copy);

        // It must be of the same concrete type
        assertTrue("duplicate should be a NamedModel", copy instanceof NamedModel);

        // Equality should hold (relies on equals implementation)
        assertEquals("duplicate should be equal to original", original, copy);

        // Changing the copy must not affect the original (shallow copy of sub‑models is acceptable)
        ((NamedModel) copy).setName("changed");
        assertNotEquals("After mutation, copy should differ from original", original.getName(), ((NamedModel) copy).getName());
    }

    /* --------------------------------------------------------------
     *  7. toString() sanity check (inherited from Model)
     * -------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrow() {
        NamedModel model = new NamedModel();
        model.setName("test");
        model.setTag("tag");
        model.setLineNumber(5);
        model.addText("some text");
        // The exact format is not part of the contract, but the method must not throw.
        assertNotNull("toString should return a non‑null string", model.toString());
    }
}
