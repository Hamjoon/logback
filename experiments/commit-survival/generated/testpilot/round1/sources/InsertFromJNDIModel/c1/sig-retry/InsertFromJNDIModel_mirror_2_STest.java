package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates two concrete instances (via a small public subclass) and
 * sets the state on the source instance using the public API. After invoking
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
    public void testMirror() {
        // create source and target instances
        TestableInsertFromJNDIModel source = new TestableInsertFromJNDIModel();
        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();

        // ---- set up source state using the public API -------------------------
        source.setName("mySourceName");               // defined in Model
        source.setJndiName("java:comp/env/myJndi");    // defined in InsertFromJNDIModel
        source.setInherit(true);                      // defined in InsertFromJNDIModel

        // ---- invoke mirror ----------------------------------------------------
        target.mirrorPublic(source);

        // ---- verify that target now has the same state as source ---------------
        assertEquals("mySourceName", target.getName());
        assertEquals("java:comp/env/myJndi", target.getJndiName());
        assertTrue(target.isInherit());
    }
}
