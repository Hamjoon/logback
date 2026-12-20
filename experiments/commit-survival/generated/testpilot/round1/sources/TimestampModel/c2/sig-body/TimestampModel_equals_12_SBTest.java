package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.TimestampModel.TimeReference;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // create a baseline instance
        TimestampModel tm1 = new TimestampModel();
        tm1.setDatePattern("yyyy-MM-dd");
        tm1.setScopeStr("myScope");
        tm1.setTimeReference(TimeReference.START);

        // identical copy – should be equal
        TimestampModel tm2 = new TimestampModel();
        tm2.setDatePattern("yyyy-MM-dd");
        tm2.setScopeStr("myScope");
        tm2.setTimeReference(TimeReference.START);
        assertTrue("Objects with identical state must be equal", tm1.equals(tm2));
        assertTrue("Equality must be symmetric", tm2.equals(tm1));

        // different datePattern – must not be equal
        TimestampModel tmDiffDate = new TimestampModel();
        tmDiffDate.setDatePattern("dd/MM/yyyy");
        tmDiffDate.setScopeStr("myScope");
        tmDiffDate.setTimeReference(TimeReference.START);
        assertFalse("Objects differing in datePattern must not be equal", tm1.equals(tmDiffDate));

        // different scopeStr – must not be equal
        TimestampModel tmDiffScope = new TimestampModel();
        tmDiffScope.setDatePattern("yyyy-MM-dd");
        tmDiffScope.setScopeStr("otherScope");
        tmDiffScope.setTimeReference(TimeReference.START);
        assertFalse("Objects differing in scopeStr must not be equal", tm1.equals(tmDiffScope));

        // different timeReference – must not be equal
        TimestampModel tmDiffRef = new TimestampModel();
        tmDiffRef.setDatePattern("yyyy-MM-dd");
        tmDiffRef.setScopeStr("myScope");
        tmDiffRef.setTimeReference(TimeReference.END);
        assertFalse("Objects differing in timeReference must not be equal", tm1.equals(tmDiffRef));

        // reflexivity
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // null comparison
        assertFalse("Object must not be equal to null", tm1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", tm1.equals("some string"));
    }
}
