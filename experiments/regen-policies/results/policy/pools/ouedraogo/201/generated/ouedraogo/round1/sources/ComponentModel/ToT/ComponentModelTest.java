package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ComponentModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance()}</li>
 *   <li>State mirroring with {@code mirror(Model)}</li>
 *   <li>Getter / setter for {@code className}</li>
 *   <li>{@code toString()} formatting</li>
 *   <li>{@code hashCode()} contract</li>
 *   <li>{@code equals(Object)} including edge cases</li>
 * </ul>
 *
 * Because {@code makeNewInstance()} and {@code mirror(Model)} are
 * {@code protected}, a small concrete subclass is defined inside the test
 * class to expose them for verification.
 */
public class ComponentModelTest {

    /**
     * Helper subclass that simply exposes the protected methods of
     * {@link ComponentModel} that we need to test.
     */
    private static class TestableComponentModel extends ComponentModel {
        public ComponentModel createNewInstance() {
            return super.makeNewInstance();
        }

        public void doMirror(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  makeNewInstance()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_returnsFreshComponentModel() {
        TestableComponentModel original = new TestableComponentModel();
        original.setTag("originalTag");
        original.setClassName("original.Class");
        original.addText("original body");

        ComponentModel copy = original.createNewInstance();

        // The copy must be a distinct instance of ComponentModel
        assertNotSame("Should be a different object", original, copy);
        assertTrue("Copy must be an instance of ComponentModel", copy instanceof ComponentModel);

        // New instance should have default (null/empty) fields – it does NOT
        // inherit state from the original because makeNewInstance() only calls
        // the default constructor.
        assertNull("className of fresh instance must be null", copy.getClassName());
        assertNull("tag of fresh instance must be null", copy.getTag());
        assertNull("bodyText of fresh instance must be null", copy.getBodyText());
        assertTrue("subModels list of fresh instance must be empty", copy.getSubModels().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  mirror(Model) – copies state from another Model                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void mirror_copiesAllRelevantFields() {
        // source model with a full set of data
        ComponentModel source = new ComponentModel();
        source.setTag("sourceTag");
        source.setClassName("com.example.Source");
        source.addText("some body text");

        // add a child model to verify that super.mirror copies sub‑models as well
        Model child = new Model(); // Model is concrete
        child.setTag("childTag");
        source.addSubModel(child);

        // target model that will receive the mirrored state
        TestableComponentModel target = new TestableComponentModel();
        target.setTag("targetTag");
        target.setClassName("com.example.Target");
        target.addText("different body");

        // perform mirroring
        target.doMirror(source);

        // verify fields inherited from Model
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Sub‑models count should be mirrored", source.getSubModels().size(),
                target.getSubModels().size());
        assertEquals("First sub‑model tag should be mirrored",
                source.getSubModels().get(0).getTag(),
                target.getSubModels().get(0).getTag());

        // verify ComponentModel‑specific field
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  getClassName / setClassName                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetClassName_normalAndEdgeValues() {
        ComponentModel model = new ComponentModel();

        // normal case
        String normal = "org.example.Foo";
        model.setClassName(normal);
        assertEquals(normal, model.getClassName());

        // empty string
        model.setClassName("");
        assertEquals("", model.getClassName());

        // null value – the class permits null
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  toString() – human readable representation                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_includesAllRelevantFields() {
        ComponentModel model = new ComponentModel();
        model.setTag("myTag");
        model.setClassName("my.package.Class");
        model.addText("body content");

        String result = model.toString();

        // Basic structure check
        assertThat(result, startsWith("ComponentModel [tag=myTag"));
        assertThat(result, containsString("className=my.package.Class"));
        assertThat(result, containsString("bodyText=body content"));
        assertThat(result, endsWith("]"));
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode() – consistency and equality contract                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void hashCode_consistentWithEquals() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag");
        a.setClassName("cls");
        a.addText("text");

        ComponentModel b = new ComponentModel();
        b.setTag("tag");
        b.setClassName("cls");
        b.addText("text");

        assertTrue("Objects that are equal must have same hashCode", a.equals(b));
        assertEquals("Equal objects must have identical hashCode", a.hashCode(), b.hashCode());

        // Change a field – hashCode should (likely) change
        b.setClassName("different");
        assertFalse("Objects with different className must not be equal", a.equals(b));
        // hashCode may collide by chance; we only assert they are not guaranteed equal
        // using a simple inequality check to catch the typical case
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  equals(Object) – comprehensive contract testing                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void equals_reflexiveSymmetricTransitive() {
        ComponentModel x = new ComponentModel();
        x.setTag("t");
        x.setClassName("c");
        x.addText("b");

        ComponentModel y = new ComponentModel();
        y.setTag("t");
        y.setClassName("c");
        y.addText("b");

        ComponentModel z = new ComponentModel();
        z.setTag("t");
        z.setClassName("c");
        z.addText("b");

        // reflexive
        assertTrue(x.equals(x));

        // symmetric
        assertTrue(x.equals(y));
        assertTrue(y.equals(x));

        // transitive
        assertTrue(y.equals(z));
        assertTrue(x.equals(z));
    }

    @Test
    public void equals_handlesNullAndDifferentTypes() {
        ComponentModel model = new ComponentModel();
        model.setClassName("c");

        // null comparison
        assertFalse("Model must not be equal to null", model.equals(null));

        // different class
        assertFalse("Model must not be equal to an instance of a different class",
                model.equals("some string"));
    }

    @Test
    public void equals_considersSuperclassFields() {
        ComponentModel a = new ComponentModel();
        a.setTag("sameTag");
        a.setClassName("sameClass");

        ComponentModel b = new ComponentModel();
        b.setTag("differentTag"); // different tag should break equality
        b.setClassName("sameClass");

        assertFalse("Different tag values must make models unequal", a.equals(b));
    }

    @Test
    public void equals_considersClassNameOnlyWhenSuperEquals() {
        ComponentModel a = new ComponentModel();
        a.setTag("tag");
        a.setClassName("ClassA");

        ComponentModel b = new ComponentModel();
        b.setTag("tag");
        b.setClassName("ClassB");

        // super.equals (Model) checks tag, lineNumber, bodyText, subModels
        // Since those are equal, only className decides the result
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_withNullClassName() {
        ComponentModel a = new ComponentModel();
        a.setTag("t");
        a.setClassName(null);

        ComponentModel b = new ComponentModel();
        b.setTag("t");
        b.setClassName(null);

        assertTrue("Both className null should be considered equal", a.equals(b));
    }

    @Test
    public void equals_classNameNullVsNonNull() {
        ComponentModel a = new ComponentModel();
        a.setTag("t");
        a.setClassName(null);

        ComponentModel b = new ComponentModel();
        b.setTag("t");
        b.setClassName("nonNull");

        assertFalse("Null className must not equal non‑null className", a.equals(b));
    }
}
