package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_mirror_2_SBTest {

    /**
     * Subclass that makes the protected {@code mirror(Model)} method visible for testing.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // ----- arrange -------------------------------------------------------
        // source model with distinct values for the fields that InsertFromJNDIModel
        // is supposed to copy.
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.as = "aliasValue";
        source.envEntryName = "java:comp/env/jdbc/TestDS";
        source.scopeStr = "session";

        // target model that will receive the mirrored values.
        TestableInsertFromJNDIModel target = new TestableInsertFromJNDIModel();

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method via the test‑exposed wrapper.
        target.invokeMirror(source);

        // ----- assert --------------------------------------------------------
        // Verify that each field defined in InsertFromJNDIModel has been copied.
        assertEquals("aliasValue", target.as);
        assertEquals("java:comp/env/jdbc/TestDS", target.envEntryName);
        assertEquals("session", target.scopeStr);
    }
}
