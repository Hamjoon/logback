/**
 * JUnit 4 test cases for {@link ch.qos.logback.core.model.TimestampModel}.
 *
 * The test suite covers:
 * 1. Extraction of all public methods with signatures.
 * 2. Basic functionality tests for each public method.
 * 3. Edge‑case and exception handling scenarios (null values, equality contracts, hashCode consistency).
 *
 * NOTE: Only the public API defined in {@code TimestampModel} and its direct super‑classes
 * ( {@code NamedModel}, {@code Model}, {@code INamedModel}) are used. No mocking frameworks are required.
 */
package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelTest {

    // -------------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) with signatures
    // -------------------------------------------------------------------------
    //
    // TimestampModel
    //   public String getKey()
    //   public void setKey(String key)
    //   public String getDatePattern()
    //   public void setDatePattern(String datePattern)
    //   public String getTimeReference()
    //   public void setTimeReference(String timeReference)
    //   public String getScopeStr()
    //   public void setScopeStr(String scopeStr)
    //   public int hashCode()
    //   public boolean equals(Object obj)
    //
    // Inherited from NamedModel / Model (used indirectly in tests)
    //   public String getName()
    //   public void setName(String name)
    //   public int hashCode()
    //   public boolean equals(Object obj)
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testKeyGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial key (name) should be null", tm.getKey());

        tm.setKey("myTimestamp");
        assertEquals("Key should be stored via setKey", "myTimestamp", tm.getKey());
        // verify that the underlying NamedModel name is the same
        assertEquals("Underlying name must match key", "myTimestamp", tm.getName());
    }

    @Test
    public void testDatePatternGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial datePattern should be null", tm.getDatePattern());

        tm.setDatePattern("yyyy-MM-dd");
        assertEquals("Date pattern must be returned correctly", "yyyy-MM-dd", tm.getDatePattern());
    }

    @Test
    public void testTimeReferenceGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial timeReference should be null", tm.getTimeReference());

        tm.setTimeReference("contextBirth");
        assertEquals("Time reference must be returned correctly", "contextBirth", tm.getTimeReference());
    }

    @Test
    public void testScopeStrGetterSetter() {
        TimestampModel tm = new TimestampModel();
        assertNull("Initial scopeStr should be null", tm.getScopeStr());

        tm.setScopeStr("local");
        assertEquals("Scope string must be returned correctly", "local", tm.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCodeBasic() {
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Both objects are empty – they should be equal
        assertTrue("Two freshly created instances must be equal", tm1.equals(tm2));
        assertEquals("Hash codes must be equal for equal objects", tm1.hashCode(), tm2.hashCode());

        // Change a property on tm2 – they must no longer be equal
        tm2.setDatePattern("yyyy");
        assertFalse("Objects differ after changing a field", tm1.equals(tm2));
        // hashCodes may differ – we only assert they are not required to be equal
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        TimestampModel tm = new TimestampModel();
        assertFalse("Object must not be equal to null", tm.equals(null));
        assertFalse("Object must not be equal to an unrelated class", tm.equals("some string"));
    }

    @Test
    public void testEqualsWithAllNullFields() {
        TimestampModel tm1 = new TimestampModel(); // all fields null
        TimestampModel tm2 = new TimestampModel(); // all fields null

        // name (key) is also null, so they should be equal
        assertTrue("Both instances have all fields null → equal", tm1.equals(tm2));
        assertEquals("Hash codes must match for null‑field objects", tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testEqualsWhenOnlyOneFieldDiffers() {
        TimestampModel base = new TimestampModel();
        base.setKey("id");
        base.setDatePattern("yyyy");
        base.setTimeReference("contextBirth");
        base.setScopeStr("global");

        // clone with same values – should be equal
        TimestampModel same = new TimestampModel();
        same.setKey("id");
        same.setDatePattern("yyyy");
        same.setTimeReference("contextBirth");
        same.setScopeStr("global");
        assertTrue("Objects with identical state must be equal", base.equals(same));

        // differ only datePattern
        TimestampModel diffDate = new TimestampModel();
        diffDate.setKey("id");
        diffDate.setDatePattern("dd/MM/yyyy");
        diffDate.setTimeReference("contextBirth");
        diffDate.setScopeStr("global");
        assertFalse("Objects differing in datePattern must not be equal", base.equals(diffDate));

        // differ only timeReference
        TimestampModel diffTime = new TimestampModel();
        diffTime.setKey("id");
        diffTime.setDatePattern("yyyy");
        diffTime.setTimeReference("someOtherReference");
        diffTime.setScopeStr("global");
        assertFalse("Objects differing in timeReference must not be equal", base.equals(diffTime));

        // differ only scopeStr
        TimestampModel diffScope = new TimestampModel();
        diffScope.setKey("id");
        diffScope.setDatePattern("yyyy");
        diffScope.setTimeReference("contextBirth");
        diffScope.setScopeStr("local");
        assertFalse("Objects differing in scopeStr must not be equal", base.equals(diffScope));
    }

    @Test
    public void testHashCodeConsistency() {
        TimestampModel tm = new TimestampModel();
        tm.setKey("k");
        tm.setDatePattern("p");
        tm.setTimeReference("r");
        tm.setScopeStr("s");

        int first = tm.hashCode();
        int second = tm.hashCode();
        assertEquals("Repeated calls to hashCode must return the same value", first, second);
    }

    @Test
    public void testSettersAcceptNullValues() {
        TimestampModel tm = new TimestampModel();

        // All setters should accept null without throwing
        tm.setKey(null);
        tm.setDatePattern(null);
        tm.setTimeReference(null);
        tm.setScopeStr(null);

        assertNull("Key should be null after setting null", tm.getKey());
        assertNull("DatePattern should be null after setting null", tm.getDatePattern());
        assertNull("TimeReference should be null after setting null", tm.getTimeReference());
        assertNull("ScopeStr should be null after setting null", tm.getScopeStr());
    }

    @Test
    public void testSymmetricEquals() {
        TimestampModel a = new TimestampModel();
        a.setKey("a");
        a.setDatePattern("dp");
        a.setTimeReference("tr");
        a.setScopeStr("s");

        TimestampModel b = new TimestampModel();
        b.setKey("a");
        b.setDatePattern("dp");
        b.setTimeReference("tr");
        b.setScopeStr("s");

        assertTrue("a.equals(b) must be true", a.equals(b));
        assertTrue("b.equals(a) must be true (symmetry)", b.equals(a));
    }

    @Test
    public void testTransitiveEquals() {
        TimestampModel a = new TimestampModel();
        a.setKey("k");
        a.setDatePattern("p");
        a.setTimeReference("r");
        a.setScopeStr("s");

        TimestampModel b = new TimestampModel();
        b.setKey("k");
        b.setDatePattern("p");
        b.setTimeReference("r");
        b.setScopeStr("s");

        TimestampModel c = new TimestampModel();
        c.setKey("k");
        c.setDatePattern("p");
        c.setTimeReference("r");
        c.setScopeStr("s");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue("Transitivity: a.equals(c) must hold", a.equals(c));
    }

    @Test
    public void testEqualsIgnoresSuperClassFieldsNotExposedBy TimestampModel() {
        // NamedModel stores a "name" field which is accessed via getKey()/setKey().
        // Changing only the superclass's internal state (via setName) must affect equality,
        // because TimestampModel.equals() ultimately delegates to super.equals() which checks name.
        TimestampModel tm1 = new TimestampModel();
        tm1.setKey("same");

        TimestampModel tm2 = new TimestampModel();
        tm2.setKey("same");

        assertTrue("Objects with same name must be equal", tm1.equals(tm2));

        // Change name only
        tm2.setKey("different");
        assertFalse("Changing the name (key) must break equality", tm1.equals(tm2));
    }

    // -------------------------------------------------------------------------
    // 4. Comprehensive test suite end
    // -------------------------------------------------------------------------
}
