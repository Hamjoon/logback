package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThenModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance}
     * method so it can be invoked from the test.
     */
    private static class TestableThenModel extends ThenModel {
        public ThenModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        TestableThenModel wrapper = new TestableThenModel();

        // invoke the protected method twice
        ThenModel instance1 = wrapper.callMakeNewInstance();
        ThenModel instance2 = wrapper.callMakeNewInstance();

        // basic contract checks
        assertNotNull("First instance should not be null", instance1);
        assertNotNull("Second instance should not be null", instance2);
        assertNotSame("Each call should return a distinct object", instance1, instance2);
        assertEquals("Returned object should be of type ThenModel",
                ThenModel.class, instance1.getClass());
        assertEquals("Returned object should be of type ThenModel",
                ThenModel.class, instance2.getClass());
    }
}
