package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates two concrete instances (via a small public subclass) and
 * uses reflection to set private state on the source instance. After invoking
 * {@code mirror} the target instance must contain exactly the same state.
 */
public class InsertFromJNDIModel_mirror_2_STest {

    /**
     * Small public subclass that simply exposes the protected {@code mirror}
     * method for testing purposes.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // create source and target instances
        TestableInsertFromJNDIModel source = new TestableInsertFromJNDIModel();
        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();

        // ---- set up source state via reflection --------------------------------
        // name (declared in the superclass Model)
        Field nameField = Model.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "mySourceName");

        // jndiName (declared in InsertFromJNDIModel)
        Field jndiNameField = InsertFromJNDIModel.class.getDeclaredField("jndiName");
        jndiNameField.setAccessible(true);
        jndiNameField.set(source, "java:comp/env/myJndi");

        // inherit (declared in InsertFromJNDIModel, boolean)
        Field inheritField = InsertFromJNDIModel.class.getDeclaredField("inherit");
        inheritField.setAccessible(true);
        inheritField.setBoolean(source, true);

        // ---- invoke mirror -------------------------------------------------------
        target.mirrorPublic(source);

        // ---- verify that target now has the same state as source ----------------
        assertEquals("mySourceName", nameField.get(target));
        assertEquals("java:comp/env/myJndi", jndiNameField.get(target));
        assertTrue(inheritField.getBoolean(target));
    }
}
