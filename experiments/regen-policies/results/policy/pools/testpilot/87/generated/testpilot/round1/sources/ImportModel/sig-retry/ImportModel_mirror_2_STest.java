package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that the protected {@code mirror} method of {@link ImportModel}
 * correctly copies the internal state (the {@code resource} attribute) from
 * one model instance to another.
 */
public class ImportModel_mirror_2_STest {

    /**
     * A thin wrapper around {@link ImportModel} that makes the protected
     * {@code mirror} method accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        void invokeMirror(Model that) {
            // call the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange – create a source ImportModel and set its internal state
        ImportModel source = new ImportModel();

        // The 'resource' field is private; set it via reflection.
        Field resourceField = ImportModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        resourceField.set(source, "classpath:sample.xml");

        // Act – mirror the source into a fresh instance
        TestableImportModel target = new TestableImportModel();
        target.invokeMirror(source);

        // Assert – the target should now contain the same resource value as the source
        String mirroredResource = (String) resourceField.get(target);
        assertEquals("classpath:sample.xml", mirroredResource);
    }
}
