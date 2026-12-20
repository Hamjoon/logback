package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter correctness for all properties.</li>
 *   <li>Equality and hash‑code contract, including null handling and
 *       interaction with the superclass {@link NamedModel}.</li>
 *   <li>The protected {@code mirror} method – exercised via reflection.</li>
 *   <li>The protected {@code makeNewInstance} method – exercised via reflection.</li>
 * </ul>
 */
public class PropertyModelTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** Creates a fully populated {@link PropertyModel} instance. */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myProperty");
        pm.setValue("someValue");
        pm.setScopeStr("context");
        pm.setFile("config.xml");
        pm.setResource("classpath:config.xml");
        pm.setTag("propertyTag");
        pm.setLineNumber(42);
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // default values are null
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set values
        pm.setName("propName");
        pm.setValue("val");
        pm.setScopeStr("local");
        pm.setFile("/tmp/file");
        pm.setResource("resourcePath");
        pm.setTag("tag");
        pm.setLineNumber(100);

        // verify getters
        assertEquals("propName", pm.getName());
        assertEquals("val", pm.getValue());
        assertEquals("local", pm.getScopeStr());
        assertEquals("/tmp/file", pm.getFile());
        assertEquals("resourcePath", pm.getResource());
        assertEquals("tag", pm.getTag());
        assertEquals(100, pm.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCode_IdenticalObjects() throws Exception {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive via a == b
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // also equals to a duplicate created via Model.duplicate (if available)
        Model dup = Model.duplicate(a);
        assertTrue(a.equals(dup));
        assertTrue(dup.equals(a));
        assertEquals(a.hashCode(), dup.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_DifferentName() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        b.setName("differentName");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
        // hashCodes may collide by chance, but inequality is the key
    }

    @Test
    public void testEqualsAndHashCode_DifferentValue() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        b.setValue("otherValue");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsAndHashCode_DifferentScopeStr() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        b.setScopeStr("otherScope");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsAndHashCode_DifferentFile() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        b.setFile("otherFile");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsAndHashCode_DifferentResource() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        b.setResource("otherResource");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        PropertyModel a = createPopulatedModel();

        assertFalse(a.equals(null));
        assertFalse(a.equals("a string"));
    }

    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        PropertyModel source = createPopulatedModel();

        // change a few values to ensure they are really copied
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setScopeStr("sourceScope");
        source.setFile("sourceFile");
        source.setResource("sourceResource");
        source.setTag("sourceTag");
        source.setLineNumber(123);

        PropertyModel target = new PropertyModel();

        // invoke protected mirror
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        // Verify that all fields (including those from NamedModel) were mirrored
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() throws Exception {
        PropertyModel original = createPopulatedModel();

        // invoke protected makeNewInstance
        PropertyModel newInstance = (PropertyModel) invokeProtected(original, "makeNewInstance", new Class<?>[0]);

        // The new instance should be of the same class but have default (null/0) fields
        assertNotSame(original, newInstance);
        assertEquals(PropertyModel.class, newInstance.getClass());

        // All fields should be null / zero
        assertNull(newInstance.getName());
        assertNull(newInstance.getValue());
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getFile());
        assertNull(newInstance.getResource());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        PropertyModel pm = createPopulatedModel();
        int originalHash = pm.hashCode();

        // Mutate a field that participates in hashCode
        pm.setValue("different");
        int mutatedHash = pm.hashCode();

        assertNotEquals("Hash code should change when a significant field changes", originalHash, mutatedHash);
    }

    @Test
    public void testEqualsWhenSuperFieldsDifferButSubFieldsSame() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // Make super (NamedModel) fields differ
        a.setName("nameA");
        b.setName("nameB");

        // Subclass fields stay equal
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithAllNullFields() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();

        // Both have null for all custom fields and also for superclass fields (name, tag)
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }
}
