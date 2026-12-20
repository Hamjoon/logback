package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_mirror_2_STest {

    /**
     * A thin wrapper around {@link ImportModel} that makes the protected {@code mirror}
     * method accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        void invokeMirror(Model that) {
            // call the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // Arrange – create a source ImportModel and set a known state
        ImportModel source = new ImportModel();
        source.setResource("classpath:sample.xml");

        // Act – mirror the source into a fresh instance
        TestableImportModel target = new TestableImportModel();
        target.invokeMirror(source);

        // Assert – the target should now contain the same resource value as the source
        assertEquals("classpath:sample.xml", target.getResource());
    }
}
