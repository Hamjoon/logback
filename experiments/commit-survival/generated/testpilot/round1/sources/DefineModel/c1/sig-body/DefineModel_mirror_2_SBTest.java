package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link DefineModel}.
 * The test uses a concrete subclass that exposes the protected method as a public
 * one, then verifies that the {@code scopeStr} field is correctly copied from the
 * source instance.
 */
public class DefineModel_mirror_2_SBTest {

    /**
     * Concrete subclass that makes the protected {@code mirror} method accessible.
     */
    private static class TestDefineModel extends DefineModel {
        /** expose the protected mirror method */
        public void mirrorPublic(DefineModel that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // arrange – create source and target instances
        TestDefineModel source = new TestDefineModel();
        TestDefineModel target = new TestDefineModel();

        // set a distinct value for the protected field 'scopeStr' on the source
        Field scopeStrField = DefineModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        scopeStrField.set(source, "myTestScope");

        // sanity check – target should not yet have the value
        assertNull("target.scopeStr should be null before mirroring", scopeStrField.get(target));

        // act – invoke the protected mirror logic via the public wrapper
        target.mirrorPublic(source);

        // assert – the target's scopeStr must now equal the source's value
        Object mirroredValue = scopeStrField.get(target);
        assertEquals("scopeStr should be copied from source to target", "myTestScope", mirroredValue);
    }
}
