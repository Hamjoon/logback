package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModel_makeNewInstance_1_SBTest {

    /**
     * Verify that {@code SiftModel#makeNewInstance()} creates a fresh, non‑null
     * {@link SiftModel} instance that is distinct from any existing instance.
     */
    @Test
    public void testMakeNewInstance() {
        // Arrange: a concrete subclass that exposes the protected method.
        class TestableSiftModel extends SiftModel {
            public SiftModel invokeMakeNewInstance() {
                return makeNewInstance();
            }
        }

        SiftModel original = new SiftModel();
        TestableSiftModel accessor = new TestableSiftModel();

        // Act: obtain a new instance via the protected method.
        SiftModel newInstance = accessor.invokeMakeNewInstance();

        // Assert: the new instance is non‑null, of the correct type, and not the same object.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of SiftModel", newInstance instanceof SiftModel);
        assertEquals("Returned object should be exactly a SiftModel", SiftModel.class, newInstance.getClass());
        assertNotSame("Returned instance should be a different object than the original", original, newInstance);
    }
}
