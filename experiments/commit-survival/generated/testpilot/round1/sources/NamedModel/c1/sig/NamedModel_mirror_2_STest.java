package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_mirror_2_STest {

    /**
     * Helper subclass that makes the protected API of {@link NamedModel}
     * accessible for the test.
     */
    private static class TestNamedModel extends NamedModel {
        // expose the protected setter
        public void setNamePublic(String name) {
            super.setName(name);
        }

        // expose the protected getter
        public String getNamePublic() {
            return super.getName();
        }

        // expose the protected mirror method
        public void mirrorModel(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // arrange – create source and target models
        TestNamedModel source = new TestNamedModel();
        TestNamedModel target = new TestNamedModel();

        // 1) copy a non‑null name
        source.setNamePublic("myTestName");
        assertNull("target name should start as null", target.getNamePublic());

        target.mirrorModel(source);
        assertEquals("target name must be copied from source",
                "myTestName", target.getNamePublic());

        // 2) copy a null name (should overwrite previous value)
        source.setNamePublic(null);
        target.mirrorModel(source);
        assertNull("target name must become null after mirroring a null name",
                target.getNamePublic());
    }
}
