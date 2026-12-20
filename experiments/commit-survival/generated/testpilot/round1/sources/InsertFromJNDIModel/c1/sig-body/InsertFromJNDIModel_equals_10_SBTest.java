package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InsertFromJNDIModel_equals_10_SBTest {

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testEquals() throws Exception {
        // two identical objects
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        setField(m1, "as", "alias");
        setField(m1, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(m1, "scopeStr", "context");

        setField(m2, "as", "alias");
        setField(m2, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(m2, "scopeStr", "context");

        // reflexive
        assertTrue(m1.equals(m1));

        // symmetric
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // different 'as' value
        InsertFromJNDIModel mDiffAs = new InsertFromJNDIModel();
        setField(mDiffAs, "as", "different");
        setField(mDiffAs, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(mDiffAs, "scopeStr", "context");
        assertFalse(m1.equals(mDiffAs));

        // different 'envEntryName' value
        InsertFromJNDIModel mDiffEnv = new InsertFromJNDIModel();
        setField(mDiffEnv, "as", "alias");
        setField(mDiffEnv, "envEntryName", "different");
        setField(mDiffEnv, "scopeStr", "context");
        assertFalse(m1.equals(mDiffEnv));

        // different 'scopeStr' value
        InsertFromJNDIModel mDiffScope = new InsertFromJNDIModel();
        setField(mDiffScope, "as", "alias");
        setField(mDiffScope, "envEntryName", "java:comp/env/jdbc/MyDB");
        setField(mDiffScope, "scopeStr", "different");
        assertFalse(m1.equals(mDiffScope));

        // null comparison
        assertFalse(m1.equals(null));

        // comparison with different class
        assertFalse(m1.equals("some string"));
    }
}
