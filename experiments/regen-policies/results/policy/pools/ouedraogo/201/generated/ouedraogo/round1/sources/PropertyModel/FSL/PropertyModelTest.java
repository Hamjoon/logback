package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Unit tests for {@link PropertyModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter methods for all properties.</li>
 *   <li>The {@code makeNewInstance()} factory method.</li>
 *   <li>The {@code mirror(Model)} method – both the PropertyModel fields and the
 *       inherited {@link NamedModel} state.</li>
 *   <li>Correctness of {@code equals(Object)} and {@code hashCode()} contracts,
 *       including handling of {@code null} fields and different object types.</li>
 * </ul>
 */
public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel instance. */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myName");
        pm.setValue("someValue");
        pm.setScopeStr("local");
        pm.setFile("config.xml");
        pm.setResource("classpath:config.xml");
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // default values should be null
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set and get each property
        pm.setName("testName");
        pm.setValue("value1");
        pm.setScopeStr("global");
        pm.setFile("/tmp/file.txt");
        pm.setResource("classpath:/resource");

        assertEquals("testName", pm.getName());
        assertEquals("value1", pm.getValue());
        assertEquals("global", pm.getScopeStr());
        assertEquals("/tmp/file.txt", pm.getFile());
        assertEquals("classpath:/resource", pm.getResource());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyModel() {
        PropertyModel prototype = new PropertyModel();
        prototype.setName("proto");
        prototype.setValue("v");
        prototype.setScopeStr("s");
        prototype.setFile("f");
        prototype.setResource("r");

        // makeNewInstance is protected; we are in the same package, so we can call it directly
        PropertyModel newInstance = prototype.makeNewInstance();

        // New instance must be of the same type and have all fields cleared (null)
        assertNotSame(prototype, newInstance);
        assertTrue(newInstance instanceof PropertyModel);
        assertNull(newInstance.getName());
        assertNull(newInstance.getValue());
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getFile());
        assertNull(newInstance.getResource());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuper() {
        PropertyModel source = createPopulatedModel();

        PropertyModel target = new PropertyModel();
        // give target different initial state to ensure it gets overwritten
        target.setName("different");
        target.setValue("oldValue");
        target.setScopeStr("oldScope");
        target.setFile("oldFile");
        target.setResource("oldResource");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that every field has been copied
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
    }

    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        PropertyModel pm = createPopulatedModel();

        // Reflexive
        assertTrue(pm.equals(pm));

        // Comparison with null
        assertFalse(pm.equals(null));

        // Comparison with different class
        assertFalse(pm.equals("a string"));
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalContent() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // Objects are distinct instances but logically equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInEachField() {
        PropertyModel base = createPopulatedModel();

        // Helper to clone and then modify one field
        PropertyModel modifyAndTest(String fieldName, Object newValue) throws Exception {
            PropertyModel copy = createPopulatedModel();
            switch (fieldName) {
                case "name":
                    copy.setName((String) newValue);
                    break;
                case "value":
                    copy.setValue((String) newValue);
                    break;
                case "scopeStr":
                    copy.setScopeStr((String) newValue);
                    break;
                case "file":
                    copy.setFile((String) newValue);
                    break;
                case "resource":
                    copy.setResource((String) newValue);
                    break;
                default:
                    throw new IllegalArgumentException("unknown field");
            }
            assertNotEquals("Objects should differ when " + fieldName + " differs", base, copy);
            // hashCodes are allowed to collide, but a change usually leads to a different hash
            assertNotEquals("HashCodes should differ when " + fieldName + " differs", base.hashCode(), copy.hashCode());
            return copy;
        }

        // Change each field individually and verify inequality
        modifyAndTest("name", "differentName");
        modifyAndTest("value", "differentValue");
        modifyAndTest("scopeStr", "differentScope");
        modifyAndTest("file", "differentFile");
        modifyAndTest("resource", "differentResource");
    }

    @Test
    public void testEqualsHandlesNullFieldsGracefully() {
        PropertyModel a = new PropertyModel();
        a.setName(null);
        a.setValue(null);
        a.setScopeStr(null);
        a.setFile(null);
        a.setResource(null);

        PropertyModel b = new PropertyModel();
        // All fields remain null – should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Now set a single non‑null field in b and verify inequality
        b.setValue("nonNull");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        PropertyModel pm = new PropertyModel();
        int initialHash = pm.hashCode();

        pm.setName("name1");
        pm.setValue("value1");
        pm.setScopeStr("scope1");
        pm.setFile("file1");
        pm.setResource("resource1");

        int afterSetHash = pm.hashCode();
        assertNotEquals("Hash code should change after mutating fields", initialHash, afterSetHash);

        // Revert to original state (all null) and verify hash returns to original value
        pm.setName(null);
        pm.setValue(null);
        pm.setScopeStr(null);
        pm.setFile(null);
        pm.setResource(null);
        assertEquals("Hash code should revert after resetting fields", initialHash, pm.hashCode());
    }
}
