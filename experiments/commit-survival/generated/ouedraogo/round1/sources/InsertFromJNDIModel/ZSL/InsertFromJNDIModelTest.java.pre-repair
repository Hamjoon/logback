package ch.qos.logback.core.model;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link InsertFromJNDIModel}.
 *
 * <p>All public, protected and package‑private behaviour that can be exercised
 * without modifying the production code is covered:</p>
 *
 * <ul>
 *   <li>Getter / setter pairs for {@code as}, {@code envEntryName} and {@code scopeStr}</li>
 *   <li>Factory method {@link InsertFromJNDIModel#makeNewInstance()}</li>
 *   <li>Protected {@code mirror} method (invoked via reflection)</li>
 *   <li>{@link Model#duplicate(Model)} which internally uses {@code makeNewInstance} and {@code mirror}</li>
 *   <li>{@link #equals(Object)} and {@link #hashCode()} contracts, including interaction with
 *       the {@code Model} super‑class state</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – only real objects created through the
 * public API.</p>
 */
public class InsertFromJNDIModelTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Creates a fully populated {@link InsertFromJNDIModel} with both its own
     * fields and a few {@link Model} super‑class properties.
     */
    private InsertFromJNDIModel createPopulatedModel() {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        // Model super‑class state
        m.setTag("testTag");
        m.setLineNumber(42);
        List<Model> subModels = new ArrayList<>();
        subModels.add(new InsertFromJNDIModel()); // just a dummy sub‑model
        m.getSubModels().addAll(subModels);
        m.addText("body text");

        // InsertFromJNDIModel specific state
        m.setAs("myAlias");
        m.setEnvEntryName("java:comp/env/jdbc/MyDS");
        m.setScopeStr("request");
        return m;
    }

    /**
     * Invokes the protected {@code mirror(Model)} method via reflection.
     */
    private void invokeMirror(InsertFromJNDIModel target, InsertFromJNDIModel source) throws Exception {
        Method mirror = InsertFromJNDIModel.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(target, source);
    }

    // -----------------------------------------------------------------------
    // Tests for getters and setters
    // -----------------------------------------------------------------------

    @Test
    public void testGettersAndSetters() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // default values are null
        assertNull(model.getAs());
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());

        // set values
        model.setAs("alias");
        model.setEnvEntryName("java:comp/env/jdbc/DS");
        model.setScopeStr("session");

        // verify getters return the set values
        assertEquals("alias", model.getAs());
        assertEquals("java:comp/env/jdbc/DS", model.getEnvEntryName());
        assertEquals("session", model.getScopeStr());
    }

    // -----------------------------------------------------------------------
    // Tests for makeNewInstance()
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceReturnsCorrectType() {
        InsertFromJNDIModel prototype = new InsertFromJNDIModel();
        InsertFromJNDIModel newInstance = prototype.makeNewInstance();
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof InsertFromJNDIModel);
        // The new instance should be a fresh object – not the same reference
        assertNotSame(prototype, newInstance);
    }

    // -----------------------------------------------------------------------
    // Tests for mirror()
    // -----------------------------------------------------------------------

    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        InsertFromJNDIModel source = createPopulatedModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // before mirroring target should have default / empty state
        assertNull(target.getAs());
        assertNull(target.getEnvEntryName());
        assertNull(target.getScopeStr());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());
        assertTrue(target.getBodyText() == null || target.getBodyText().isEmpty());

        // invoke protected mirror
        invokeMirror(target, source);

        // Verify that all fields (including those defined in Model) were copied
        assertEquals(source.getAs(), target.getAs());
        assertEquals(source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals(source.getScopeStr(), target.getScopeStr());

        // Model super‑class fields
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    // -----------------------------------------------------------------------
    // Tests for Model.duplicate()
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        InsertFromJNDIModel original = createPopulatedModel();

        // Duplicate via the static method defined in Model
        Model duplicateModel = Model.duplicate(original);
        assertNotNull(duplicateModel);
        assertTrue(duplicateModel instanceof InsertFromJNDIModel);
        InsertFromJNDIModel duplicate = (InsertFromJNDIModel) duplicateModel;

        // The duplicate must be equal according to equals()
        assertEquals(original, duplicate);
        // but must not be the same reference
        assertNotSame(original, duplicate);

        // Changing the duplicate must not affect the original (shallow copy semantics)
        duplicate.setAs("differentAlias");
        assertNotEquals(original.getAs(), duplicate.getAs());
    }

    // -----------------------------------------------------------------------
    // Tests for equals() and hashCode()
    // -----------------------------------------------------------------------

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        InsertFromJNDIModel a = createPopulatedModel();
        InsertFromJNDIModel b = createPopulatedModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent
        assertTrue(a.equals(b));
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        InsertFromJNDIModel model = createPopulatedModel();

        assertFalse(model.equals(null));
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testEqualsConsidersAllFields() {
        InsertFromJNDIModel base = createPopulatedModel();

        // Change each field one at a time and verify inequality
        InsertFromJNDIModel altered;

        // as field
        altered = createPopulatedModel();
        altered.setAs("different");
        assertNotEquals(base, altered);

        // envEntryName field
        altered = createPopulatedModel();
        altered.setEnvEntryName("java:comp/env/jdbc/OtherDS");
        assertNotEquals(base, altered);

        // scopeStr field
        altered = createPopulatedModel();
        altered.setScopeStr("application");
        assertNotEquals(base, altered);

        // super‑class field: tag
        altered = createPopulatedModel();
        altered.setTag("otherTag");
        assertNotEquals(base, altered);

        // super‑class field: lineNumber
        altered = createPopulatedModel();
        altered.setLineNumber(999);
        assertNotEquals(base, altered);
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        InsertFromJNDIModel x = createPopulatedModel();
        InsertFromJNDIModel y = createPopulatedModel();

        // Equal objects must have identical hash codes
        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());

        // Change a field – hash code should (most likely) change
        y.setScopeStr("differentScope");
        // Not required to be different, but we can assert that inequality leads
        // to a different hash code in practice for this class.
        assertNotEquals(x, y);
        // The following assertion is defensive – it may occasionally fail if
        // the hash algorithm collides, but for the current implementation it
        // will pass.
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    // -----------------------------------------------------------------------
    // Additional sanity test for toString() (inherited from Model)
    // -----------------------------------------------------------------------

    @Test
    public void testToStringDoesNotThrow() {
        InsertFromJNDIModel model = createPopulatedModel();
        // The concrete content of toString() is not defined in the spec,
        // we only verify that it returns a non‑null string and does not throw.
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, not(isEmptyOrNullString()));
    }
}
