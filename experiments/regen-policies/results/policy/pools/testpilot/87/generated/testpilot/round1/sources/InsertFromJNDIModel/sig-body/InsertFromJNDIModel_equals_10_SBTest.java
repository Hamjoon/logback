package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#equals(Object)}.
 */
public class InsertFromJNDIModel_equals_10_SBTest {

    /**
     * Verifies the contract of {@code InsertFromJNDIModel.equals(Object)}:
     * <ul>
     *   <li>reflexive</li>
     *   <li>symmetrical for equal instances</li>
     *   <li>returns {@code false} for {@code null}</li>
     *   <li>returns {@code false} for objects of a different class</li>
     *   <li>returns {@code false} when any of the significant fields differ</li>
     * </ul>
     */
    @Test
    public void testEquals() throws Exception {
        // --- create two equal instances -------------------------------------------------
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        setField(m1, "as", "myAs");
        setField(m1, "envEntryName", "myEnv");
        setField(m1, "scopeStr", "myScope");

        setField(m2, "as", "myAs");
        setField(m2, "envEntryName", "myEnv");
        setField(m2, "scopeStr", "myScope");

        // reflexive
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // symmetrical & consistent for equal objects
        assertTrue("Objects with identical state must be equal", m1.equals(m2));
        assertTrue("Symmetry: second object must also be equal to first", m2.equals(m1));

        // --- null comparison -----------------------------------------------------------
        assertFalse("Equals must return false when compared with null", m1.equals(null));

        // --- different class comparison ------------------------------------------------
        Object otherClass = new Object();
        assertFalse("Equals must return false when compared with an object of another class", m1.equals(otherClass));

        // --- objects that differ in one field -------------------------------------------
        InsertFromJNDIModel mDiffAs = new InsertFromJNDIModel();
        setField(mDiffAs, "as", "differentAs");
        setField(mDiffAs, "envEntryName", "myEnv");
        setField(mDiffAs, "scopeStr", "myScope");
        assertFalse("Objects differing in 'as' must not be equal", m1.equals(mDiffAs));

        InsertFromJNDIModel mDiffEnv = new InsertFromJNDIModel();
        setField(mDiffEnv, "as", "myAs");
        setField(mDiffEnv, "envEntryName", "differentEnv");
        setField(mDiffEnv, "scopeStr", "myScope");
        assertFalse("Objects differing in 'envEntryName' must not be equal", m1.equals(mDiffEnv));

        InsertFromJNDIModel mDiffScope = new InsertFromJNDIModel();
        setField(mDiffScope, "as", "myAs");
        setField(mDiffScope, "envEntryName", "myEnv");
        setField(mDiffScope, "scopeStr", "differentScope");
        assertFalse("Objects differing in 'scopeStr' must not be equal", m1.equals(mDiffScope));
    }

    /**
     * Utility that sets a (possibly private) field via reflection.
     *
     * @param target the object whose field should be modified
     * @param name   the field name
     * @param value  the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
