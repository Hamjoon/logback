package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_equals_10_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create first instance with a set of values
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        setField(a, "as", "alias");
        setField(a, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(a, "scopeStr", "global");

        // create second instance with identical values
        InsertFromJNDIModel b = new InsertFromJNDIModel();
        setField(b, "as", "alias");
        setField(b, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(b, "scopeStr", "global");

        // create third instance that differs in one field
        InsertFromJNDIModel c = new InsertFromJNDIModel();
        setField(c, "as", "different");
        setField(c, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(c, "scopeStr", "global");

        // reflexive
        assertTrue("Object should be equal to itself", a.equals(a));

        // symmetric
        assertTrue("Objects with identical state should be equal (a vs b)", a.equals(b));
        assertTrue("Objects with identical state should be equal (b vs a)", b.equals(a));

        // inequality when a field differs
        assertFalse("Objects differing in 'as' should not be equal", a.equals(c));

        // null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));

        // another inequality case: different envEntryName
        InsertFromJNDIModel d = new InsertFromJNDIModel();
        setField(d, "as", "alias");
        setField(d, "envEntryName", "java:comp/env/jdbc/OtherDB");
        setField(d, "scopeStr", "global");
        assertFalse("Objects differing in 'envEntryName' should not be equal", a.equals(d));

        // another inequality case: different scopeStr
        InsertFromJNDIModel e = new InsertFromJNDIModel();
        setField(e, "as", "alias");
        setField(e, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(e, "scopeStr", "local");
        assertFalse("Objects differing in 'scopeStr' should not be equal", a.equals(e));
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
