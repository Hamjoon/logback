package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * JUnit 4 test suite for {@link PropertyModel}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public getters and setters.</li>
 *   <li>Basic contract of {@code equals(Object)} and {@code hashCode()}.</li>
 *   <li>Edge‑case scenarios such as {@code null} values, empty strings,
 *       comparison with different types and with {@code null}.</li>
 * </ul>
 */
public class PropertyModelTest {

    /* --------------------------------------------------------------------- */
    /*  List of public methods (including overridden ones) in PropertyModel   */
    /* --------------------------------------------------------------------- */
    // public String getValue()
    // public void setValue(String value)
    // public String getScopeStr()
    // public void setScopeStr(String scopeStr)
    // public String getFile()
    // public void setFile(String file)
    // public String getResource()
    // public void setResource(String resource)
    // public int hashCode()
    // public boolean equals(Object obj)

    /* --------------------------------------------------------------------- */
    /*  Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetValue() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getValue());

        pm.setValue("myValue");
        assertEquals("myValue", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());
    }

    @Test
    public void testGetSetScopeStr() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getScopeStr());

        pm.setScopeStr("local");
        assertEquals("local", pm.getScopeStr());

        pm.setScopeStr("");
        assertEquals("", pm.getScopeStr());

        pm.setScopeStr(null);
        assertNull(pm.getScopeStr());
    }

    @Test
    public void testGetSetFile() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getFile());

        pm.setFile("/path/to/file");
        assertEquals("/path/to/file", pm.getFile());

        pm.setFile("");
        assertEquals("", pm.getFile());

        pm.setFile(null);
        assertNull(pm.getFile());
    }

    @Test
    public void testGetSetResource() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getResource());

        pm.setResource("classpath:myresource");
        assertEquals("classpath:myresource", pm.getResource());

        pm.setResource("");
        assertEquals("", pm.getResource());

        pm.setResource(null);
        assertNull(pm.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  Equality contract tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsSelf() {
        PropertyModel pm = new PropertyModel();
        pm.setName("prop");
        pm.setValue("v");
        pm.setScopeStr("s");
        pm.setFile("f");
        pm.setResource("r");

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
        String other = "I am not a PropertyModel";
        assertFalse(pm.equals(other));
    }

    @Test
    public void testEqualsIdenticalProperties() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();

        // Set identical values (including name inherited from NamedModel)
        a.setName("sameName");
        b.setName("sameName");

        a.setValue("value");
        b.setValue("value");

        a.setScopeStr("scope");
        b.setScopeStr("scope");

        a.setFile("file.txt");
        b.setFile("file.txt");

        a.setResource("resource");
        b.setResource("resource");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();

        a.setName(null);
        b.setName(null);

        // All other fields remain null (default)
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWhenOneFieldDiffers() {
        PropertyModel base = new PropertyModel();
        base.setName("name");
        base.setValue("val");
        base.setScopeStr("scope");
        base.setFile("file");
        base.setResource("res");

        // Change each field one at a time and verify inequality
        PropertyModel diff = new PropertyModel();
        diff.setName("name");
        diff.setValue("val");
        diff.setScopeStr("scope");
        diff.setFile("file");
        diff.setResource("res");

        // value differs
        diff.setValue("different");
        assertFalse(base.equals(diff));
        diff.setValue("val"); // reset

        // scopeStr differs
        diff.setScopeStr("different");
        assertFalse(base.equals(diff));
        diff.setScopeStr("scope");

        // file differs
        diff.setFile("differentFile");
        assertFalse(base.equals(diff));
        diff.setFile("file");

        // resource differs
        diff.setResource("differentRes");
        assertFalse(base.equals(diff));
        diff.setResource("res");
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode contract tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCodeConsistency() {
        PropertyModel pm = new PropertyModel();
        pm.setName("consistent");
        pm.setValue("v");
        pm.setScopeStr("s");
        pm.setFile("f");
        pm.setResource("r");

        int first = pm.hashCode();
        int second = pm.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        PropertyModel pm = new PropertyModel();
        pm.setName("test");
        pm.setValue("v1");
        int hash1 = pm.hashCode();

        pm.setValue("v2");
        int hash2 = pm.hashCode();

        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testHashCodeEqualityForEqualObjects() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();

        a.setName("n");
        b.setName("n");

        a.setValue("v");
        b.setValue("v");

        a.setScopeStr("s");
        b.setScopeStr("s");

        a.setFile("f");
        b.setFile("f");

        a.setResource("r");
        b.setResource("r");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Additional edge‑case tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSettersAcceptEmptyStrings() {
        PropertyModel pm = new PropertyModel();

        pm.setValue("");
        pm.setScopeStr("");
        pm.setFile("");
        pm.setResource("");

        assertEquals("", pm.getValue());
        assertEquals("", pm.getScopeStr());
        assertEquals("", pm.getFile());
        assertEquals("", pm.getResource());
    }

    @Test
    public void testEqualsIsSymmetricAndTransitive() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();
        PropertyModel c = new PropertyModel();

        a.setName("n");
        b.setName("n");
        c.setName("n");

        a.setValue("v");
        b.setValue("v");
        c.setValue("v");

        a.setScopeStr("s");
        b.setScopeStr("s");
        c.setScopeStr("s");

        a.setFile("f");
        b.setFile("f");
        c.setFile("f");

        a.setResource("r");
        b.setResource("r");
        c.setResource("r");

        // symmetry
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitivity
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
