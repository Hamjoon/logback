package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.INamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link DefineModel}.
 *
 * These tests verify:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance} method.</li>
 *   <li>Correct copying of state using the protected {@code mirror} method.</li>
 *   <li>Getter / setter for {@code scopeStr}.</li>
 *   <li>Equality and hash‑code contracts, including interactions with inherited fields.</li>
 * </ul>
 *
 * The test class resides in the same package as the class under test, allowing direct
 * access to protected members without the need for reflection or subclassing.
 */
public class DefineModelTest {

    /**
     * Helper that creates a fully populated {@code DefineModel} instance.
     */
    private DefineModel createPopulatedModel(String name, String className, String scopeStr) {
        DefineModel model = new DefineModel();
        // Inherited properties
        model.setName(name);
        model.setClassName(className);
        // DefineModel specific property
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        DefineModel original = new DefineModel();
        original.setName("original");
        original.setScopeStr("originalScope");

        // Protected method accessible because test is in the same package
        DefineModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned instance must be of type DefineModel", copy instanceof DefineModel);

        // New instance should have default (null) values for all fields
        assertNull("Name should be null in fresh instance", copy.getName());
        assertNull("Class name should be null in fresh instance", copy.getClassName());
        assertNull("Scope string should be null in fresh instance", copy.getScopeStr());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Source model with all fields set
        DefineModel source = createPopulatedModel("srcName", "srcClass", "srcScope");

        // Destination model with different initial values
        DefineModel destination = createPopulatedModel("dstName", "dstClass", "dstScope");

        // Perform the mirror operation (protected, accessible in same package)
        destination.mirror(source);

        // Verify that inherited fields are copied
        assertEquals("Name should be mirrored", source.getName(), destination.getName());
        assertEquals("Class name should be mirrored", source.getClassName(), destination.getClassName());

        // Verify DefineModel‑specific field is copied
        assertEquals("Scope string should be mirrored", source.getScopeStr(), destination.getScopeStr());
    }

    @Test
    public void testScopeStrGetterSetter() {
        DefineModel model = new DefineModel();

        // Default should be null
        assertNull("Default scopeStr should be null", model.getScopeStr());

        // Set a value and verify getter
        model.setScopeStr("myScope");
        assertEquals("Getter should return the value set via setter", "myScope", model.getScopeStr());

        // Change the value to another string
        model.setScopeStr("anotherScope");
        assertEquals("Getter should reflect the updated value", "anotherScope", model.getScopeStr());

        // Set to null explicitly
        model.setScopeStr(null);
        assertNull("Getter should return null after setting null", model.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalObjects() {
        DefineModel a = createPopulatedModel("sameName", "sameClass", "sameScope");
        DefineModel b = createPopulatedModel("sameName", "sameClass", "sameScope");

        // Equality checks
        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Symmetric equality must hold", b.equals(a));
        assertTrue("Object must be equal to itself", a.equals(a));

        // Hash code contract
        assertEquals("Equal objects must have identical hash codes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInScopeStr() {
        DefineModel base = createPopulatedModel("name", "class", "scopeA");
        DefineModel diffScope = createPopulatedModel("name", "class", "scopeB");

        assertFalse("Objects differing only in scopeStr must not be equal", base.equals(diffScope));
        assertFalse("Hash codes should likely differ when scopeStr differs", base.hashCode() == diffScope.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInInheritedFields() {
        DefineModel base = createPopulatedModel("nameA", "classA", "scope");
        DefineModel diffName = createPopulatedModel("nameB", "classA", "scope");
        DefineModel diffClass = createPopulatedModel("nameA", "classB", "scope");

        assertFalse("Different name should break equality", base.equals(diffName));
        assertFalse("Different className should break equality", base.equals(diffClass));
    }

    @Test
    public void testEqualsAgainstNullAndOtherClass() {
        DefineModel model = new DefineModel();
        assertFalse("Model should not be equal to null", model.equals(null));
        assertFalse("Model should not be equal to an instance of a different class", model.equals("someString"));
    }

    @Test
    public void testHashCodeVariesWithStateChanges() {
        DefineModel model = new DefineModel();
        int hashBefore = model.hashCode();

        model.setName("name1");
        int hashAfterName = model.hashCode();
        assertNotEquals("Hash code should change after setting name", hashBefore, hashAfterName);

        model.setClassName("class1");
        int hashAfterClass = model.hashCode();
        assertNotEquals("Hash code should change after setting className", hashAfterName, hashAfterClass);

        model.setScopeStr("scope1");
        int hashAfterScope = model.hashCode();
        assertNotEquals("Hash code should change after setting scopeStr", hashAfterClass, hashAfterScope);
    }

    @Test
    public void testToStringContainsClassName() {
        DefineModel model = new DefineModel();
        model.setName("testName");
        model.setScopeStr("testScope");

        String stringRep = model.toString();

        // The exact format is defined in the superclass; we only assert that it mentions the class name.
        assertThat("toString should contain the simple class name", stringRep, Matchers.containsString(DefineModel.class.getSimpleName()));
        // Also ensure that the name we set appears (common behaviour of ComponentModel/NamedComponentModel)
        assertThat(stringRep, Matchers.containsString("testName"));
    }
}
