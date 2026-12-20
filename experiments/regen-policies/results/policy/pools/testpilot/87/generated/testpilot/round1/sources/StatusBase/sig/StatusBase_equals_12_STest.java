package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_equals_12_STest {

    @Test
    public void testEquals() {
        // identical objects (same reference)
        StatusBase sb1 = new StatusBase(StatusBase.INFO, "same message", null);
        assertTrue("Object should be equal to itself", sb1.equals(sb1));

        // equal objects (same state)
        StatusBase sb2 = new StatusBase(StatusBase.INFO, "same message", null);
        assertTrue("Objects with identical state should be equal", sb1.equals(sb2));
        assertTrue("Symmetry: second object should be equal to first", sb2.equals(sb1));

        // null comparison
        assertFalse("Object should not be equal to null", sb1.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class", sb1.equals("some string"));

        // different level
        StatusBase sbDiffLevel = new StatusBase(StatusBase.ERROR, "same message", null);
        assertFalse("Objects with different level should not be equal", sb1.equals(sbDiffLevel));

        // different message
        StatusBase sbDiffMsg = new StatusBase(StatusBase.INFO, "different message", null);
        assertFalse("Objects with different message should not be equal", sb1.equals(sbDiffMsg));

        // same throwable reference
        Throwable t = new RuntimeException("boom");
        StatusBase sbWithThrowable1 = new StatusBase(StatusBase.INFO, "msg", t);
        StatusBase sbWithThrowable2 = new StatusBase(StatusBase.INFO, "msg", t);
        assertTrue("Objects with the same throwable reference should be equal", sbWithThrowable1.equals(sbWithThrowable2));

        // different throwable instances (same content but different objects)
        Throwable t2 = new RuntimeException("boom");
        StatusBase sbWithThrowable3 = new StatusBase(StatusBase.INFO, "msg", t2);
        assertFalse("Objects with different throwable instances should not be equal", sbWithThrowable1.equals(sbWithThrowable3));
    }
}
