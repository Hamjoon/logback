package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * JUnit 4 test suite for {@link PropertyModel}.
 */
public class PropertyModelTest {

    /** Helper to invoke a protected method via reflection. */
    private Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    /** Helper to invoke a protected method with arguments via reflection. */
    private Object invokeProtected(Object target, String methodName, Object... args) throws Exception {
        Class<?>[] paramTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            paramTypes[i] = args[i] == null ? Object.class : args[i].getClass();
        }
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    // -------------------------------------------------------------------------
    // Public method list (extracted from PropertyModel)
    // -------------------------------------------------------------------------
    // public String getValue()
    // public void setValue(String)
    // public String getScopeStr()
    // public void setScopeStr(String)
    // public String getFile()
    // public void setFile(String)
    // public String getResource()
    // public void setResource(String)
    // public int hashCode()
    // public boolean equals(Object)
    // protected PropertyModel makeNewInstance()
    // protected void mirror(Model)

    // -------------------------------------------------------------------------
    // Basic getter / setter tests
    // -------------------------------------------------------------------------
    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        pm.setValue("myValue");
        assertEquals("myValue", pm.getValue());

        pm.setScopeStr("myScope");
        assertEquals("myScope", pm.getScopeStr());

        pm.setFile("myFile");
        assertEquals("myFile", pm.getFile());

        pm.setResource("myResource");
        assertEquals("myResource", pm.getResource());
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsSelf() {
        PropertyModel pm = new PropertyModel();
        pm.setName("name");
        pm.setValue("value");
        pm.setScopeStr("scope");
        pm.setFile("file");
        pm.setResource("resource");

        assertTrue(pm.equals(pm));
    }

    @Test
    public void testEqualsNull() {
        PropertyModel pm = new PropertyModel();
        assertFalse(pm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyModel pm = new PropertyModel();
        assertFalse(pm.equals("a string"));
    }

    @Test
    public void testEqualsSameValues() {
        PropertyModel a = new PropertyModel();
        a.setName("n");
        a.setValue("v");
        a.setScopeStr("s");
        a.setFile("f");
        a.setResource("r");

        PropertyModel b = new PropertyModel();
        b.setName("n");
        b.setValue("v");
        b.setScopeStr("s");
        b.setFile("f");
        b.setResource("r");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel a = new PropertyModel(); // all fields null
        PropertyModel b = new PropertyModel(); // all fields null
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testNotEqualsWhenDifferentValue() {
        PropertyModel base = new PropertyModel();
        base.setName("n");
        base.setValue("v");
        base.setScopeStr("s");
        base.setFile("f");
        base.setResource("r");

        PropertyModel diff = new PropertyModel();
        diff.setName("n");
        diff.setValue("different");
        diff.setScopeStr("s");
        diff.setFile("f");
        diff.setResource("r");

        assertFalse(base.equals(diff));
    }

    @Test
    public void testNotEqualsWhenDifferentScopeStr() {
        PropertyModel base = new PropertyModel();
        base.setName("n");
        base.setValue("v");
        base.setScopeStr("s");
        base.setFile("f");
        base.setResource("r");

        PropertyModel diff = new PropertyModel();
        diff.setName("n");
        diff.setValue("v");
        diff.setScopeStr("different");
        diff.setFile("f");
        diff.setResource("r");

        assertFalse(base.equals(diff));
    }

    @Test
    public void testNotEqualsWhenDifferentFile() {
        PropertyModel base = new PropertyModel();
        base.setName("n");
        base.setValue("v");
        base.setScopeStr("s");
        base.setFile("f");
        base.setResource("r");

        PropertyModel diff = new PropertyModel();
        diff.setName("n");
        diff.setValue("v");
        diff.setScopeStr("s");
        diff.setFile("different");
        diff.setResource("r");

        assertFalse(base.equals(diff));
    }

    @Test
    public void testNotEqualsWhenDifferentResource() {
        PropertyModel base = new PropertyModel();
        base.setName("n");
        base.setValue("v");
        base.setScopeStr("s");
        base.setFile("f");
        base.setResource("r");

        PropertyModel diff = new PropertyModel();
        diff.setName("n");
        diff.setValue("v");
        diff.setScopeStr("s");
        diff.setFile("f");
        diff.setResource("different");

        assertFalse(base.equals(diff));
    }

    // -------------------------------------------------------------------------
    // hashCode consistency tests
    // -------------------------------------------------------------------------
    @Test
    public void testHashCodeConsistency() {
        PropertyModel pm = new PropertyModel();
        pm.setName("name");
        pm.setValue("value");
        pm.setScopeStr("scope");
        pm.setFile("file");
        pm.setResource("resource");

        int first = pm.hashCode();
        int second = pm.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCodeWithNullFields() {
        PropertyModel pm = new PropertyModel(); // all fields null, should not throw
        // just ensure no NPE and a deterministic integer is returned
        int hash = pm.hashCode();
        // calling again should give same result
        assertEquals(hash, pm.hashCode());
    }

    // -------------------------------------------------------------------------
    // Protected method tests via reflection
    // -------------------------------------------------------------------------
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        PropertyModel original = new PropertyModel();
        original.setName("orig");
        original.setValue("val");

        PropertyModel newInstance = (PropertyModel) invokeProtected(original, "makeNewInstance");
        assertNotNull(newInstance);
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof PropertyModel);
        // new instance should have default (null) fields
        assertNull(newInstance.getName());
        assertNull(newInstance.getValue());
    }

    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        PropertyModel source = new PropertyModel();
        source.setName("sourceName");
        source.setValue("srcValue");
        source.setScopeStr("srcScope");
        source.setFile("srcFile");
        source.setResource("srcResource");

        PropertyModel target = new PropertyModel();
        target.setName("targetName"); // different initial values to ensure overwrite

        // invoke protected mirror(source) on target
        invokeProtected(target, "mirror", (Model) source);

        // Verify that all fields have been copied
        assertEquals("sourceName", target.getName());
        assertEquals("srcValue", target.getValue());
        assertEquals("srcScope", target.getScopeStr());
        assertEquals("srcFile", target.getFile());
        assertEquals("srcResource", target.getResource());
    }

    @Test
    public void testMirrorWithNullFields() throws Exception {
        PropertyModel source = new PropertyModel(); // all fields null
        PropertyModel target = new PropertyModel();
        target.setName("nonNull");
        target.setValue("nonNull");
        target.setScopeStr("nonNull");
        target.setFile("nonNull");
        target.setResource("nonNull");

        invokeProtected(target, "mirror", (Model) source);

        // All fields should become null after mirroring
        assertNull(target.getName());
        assertNull(target.getValue());
        assertNull(target.getScopeStr());
        assertNull(target.getFile());
        assertNull(target.getResource());
    }

    // -------------------------------------------------------------------------
    // Edge case: large strings
    // -------------------------------------------------------------------------
    @Test
    public void testLargeStringValues() {
        String large = "x".repeat(10_000);
        PropertyModel pm = new PropertyModel();
        pm.setValue(large);
        pm.setScopeStr(large);
        pm.setFile(large);
        pm.setResource(large);

        assertEquals(large, pm.getValue());
        assertEquals(large, pm.getScopeStr());
        assertEquals(large, pm.getFile());
        assertEquals(large, pm.getResource());

        // Equality with another instance having same large strings
        PropertyModel other = new PropertyModel();
        other.setValue(large);
        other.setScopeStr(large);
        other.setFile(large);
        other.setResource(large);

        assertTrue(pm.equals(other));
        assertEquals(pm.hashCode(), other.hashCode());
    }
}
