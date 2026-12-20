package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive unit tests for {@link TimestampModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default construction and initial state.</li>
 *   <li>Getter / setter pairs for all mutable properties.</li>
 *   <li>Key handling (delegates to {@link NamedModel#getName()} / {@link NamedModel#setName(String)}).</li>
 *   <li>Equality and hash‑code contracts, including interaction with the superclass.</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection.</li>
 *   <li>Mirroring of another {@code TimestampModel} (including superclass fields).</li>
 * </ul>
 */
public class TimestampModelTest {

    /**
     * Verify that a freshly created instance has all mutable fields set to {@code null}
     * and that the name (inherited from {@link NamedModel}) is also {@code null}.
     */
    @Test
    public void testDefaultState() {
        TimestampModel model = new TimestampModel();

        assertNull("datePattern should be null by default", model.getDatePattern());
        assertNull("timeReference should be null by default", model.getTimeReference());
        assertNull("scopeStr should be null by default", model.getScopeStr());
        assertNull("name (key) should be null by default", model.getName());
    }

    /**
     * Test the simple getter / setter pairs for the three string properties.
     */
    @Test
    public void testGettersAndSetters() {
        TimestampModel model = new TimestampModel();

        model.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", model.getDatePattern());

        model.setTimeReference("epoch");
        assertEquals("epoch", model.getTimeReference());

        model.setScopeStr("local");
        assertEquals("local", model.getScopeStr());
    }

    /**
     * The {@code getKey} / {@code setKey} methods are thin wrappers around the
     * {@code name} property supplied by {@link NamedModel}.
     */
    @Test
    public void testKeyDelegation() {
        TimestampModel model = new TimestampModel();

        // set via key
        model.setKey("myKey");
        assertEquals("myKey", model.getKey());
        // also verify that the underlying name matches
        assertEquals("myKey", model.getName());

        // change via name and ensure key reflects the change
        model.setName("anotherKey");
        assertEquals("anotherKey", model.getKey());
    }

    /**
     * Equality contract:
     * <ul>
     *   <li>Reflexive</li>
     *   <li>Symmetric</li>
     *   <li>Consistent with {@code hashCode}</li>
     *   <li>Handles {@code null} and different classes gracefully</li>
     * </ul>
     */
    @Test
    public void testEqualsAndHashCode() {
        TimestampModel a = new TimestampModel();
        a.setName("id1");
        a.setDatePattern("yyyy");
        a.setTimeReference("epoch");
        a.setScopeStr("global");

        TimestampModel b = new TimestampModel();
        b.setName("id1");
        b.setDatePattern("yyyy");
        b.setTimeReference("epoch");
        b.setScopeStr("global");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & consistent
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetry", b.equals(a));

        // hashCode consistency
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change each field one by one and verify inequality
        TimestampModel altered = new TimestampModel();
        altered.setName("id1");
        altered.setDatePattern("yyyy");
        altered.setTimeReference("epoch");
        altered.setScopeStr("global");

        // Different name
        altered.setName("different");
        assertFalse("Different name should break equality", a.equals(altered));
        altered.setName("id1"); // restore

        // Different datePattern
        altered.setDatePattern("MM-dd");
        assertFalse("Different datePattern should break equality", a.equals(altered));
        altered.setDatePattern("yyyy"); // restore

        // Different timeReference
        altered.setTimeReference("realtime");
        assertFalse("Different timeReference should break equality", a.equals(altered));
        altered.setTimeReference("epoch"); // restore

        // Different scopeStr
        altered.setScopeStr("local");
        assertFalse("Different scopeStr should break equality", a.equals(altered));

        // Comparison with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // Comparison with different class
        Model other = new Model() {}; // anonymous subclass of Model
        assertFalse("Object must not be equal to a different class", a.equals(other));
    }

    /**
     * Verify that the protected {@code makeNewInstance()} method creates a fresh
     * {@link TimestampModel} instance that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        TimestampModel original = new TimestampModel();
        original.setName("original");
        original.setDatePattern("yyyy");

        // Access the protected method using reflection
        Method makeNewInstance = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstanceObj = makeNewInstance.invoke(original);

        assertTrue("Returned object must be a TimestampModel", newInstanceObj instanceof TimestampModel);
        TimestampModel newInstance = (TimestampModel) newInstanceObj;

        // The new instance should be a different object with default values
        assertNotSame("New instance must be a different object", original, newInstance);
        assertNull("Name of new instance should be null", newInstance.getName());
        assertNull("datePattern of new instance should be null", newInstance.getDatePattern());
    }

    /**
     * The {@code mirror} method should copy all mutable fields from the source
     * model, including the fields defined in {@link NamedModel}.
     */
    @Test
    public void testMirrorCopiesAllFields() {
        // Source model with a full set of values
        TimestampModel source = new TimestampModel();
        source.setName("sourceName");
        source.setDatePattern("dd/MM/yyyy");
        source.setTimeReference("startup");
        source.setScopeStr("session");

        // Target model starts empty
        TimestampModel target = new TimestampModel();

        // Perform mirroring
        target.mirror(source);

        // Verify that all fields, including the inherited name, have been copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("datePattern should be mirrored", source.getDatePattern(), target.getDatePattern());
        assertEquals("timeReference should be mirrored", source.getTimeReference(), target.getTimeReference());
        assertEquals("scopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());
    }

    /**
     * Ensure that {@code hashCode} incorporates the superclass hash as well as
     * the three string fields. Changing any of those fields must change the hash.
     */
    @Test
    public void testHashCodeVariation() {
        TimestampModel base = new TimestampModel();
        base.setName("base");
        base.setDatePattern("pattern");
        base.setTimeReference("ref");
        base.setScopeStr("scope");

        int originalHash = base.hashCode();

        // Change datePattern
        TimestampModel altered = new TimestampModel();
        altered.setName("base");
        altered.setDatePattern("different");
        altered.setTimeReference("ref");
        altered.setScopeStr("scope");
        assertNotEquals("Hash should change when datePattern changes", originalHash, altered.hashCode());

        // Change timeReference
        altered = new TimestampModel();
        altered.setName("base");
        altered.setDatePattern("pattern");
        altered.setTimeReference("different");
        altered.setScopeStr("scope");
        assertNotEquals("Hash should change when timeReference changes", originalHash, altered.hashCode());

        // Change scopeStr
        altered = new TimestampModel();
        altered.setName("base");
        altered.setDatePattern("pattern");
        altered.setTimeReference("ref");
        altered.setScopeStr("different");
        assertNotEquals("Hash should change when scopeStr changes", originalHash, altered.hashCode());

        // Change name (superclass field)
        altered = new TimestampModel();
        altered.setName("different");
        altered.setDatePattern("pattern");
        altered.setTimeReference("ref");
        altered.setScopeStr("scope");
        assertNotEquals("Hash should change when name changes", originalHash, altered.hashCode());
    }
}
