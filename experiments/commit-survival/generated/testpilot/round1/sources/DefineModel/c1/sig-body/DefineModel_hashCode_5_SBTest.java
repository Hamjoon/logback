package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // two instances with the same scopeStr should have identical hash codes
        DefineModel dm1 = new DefineModel();
        dm1.setScopeStr("myScope");
        DefineModel dm2 = new DefineModel();
        dm2.setScopeStr("myScope");
        assertEquals("Hash codes must be equal for identical state", dm1.hashCode(), dm2.hashCode());

        // changing the scopeStr must change the hash code (most likely)
        DefineModel dm3 = new DefineModel();
        dm3.setScopeStr("otherScope");
        assertNotEquals("Hash codes should differ when scopeStr differs", dm1.hashCode(), dm3.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = dm1.hashCode();
        int second = dm1.hashCode();
        assertEquals("Hash code must be deterministic", first, second);

        // null scopeStr handling – two default instances should have the same hash code
        DefineModel dmNull1 = new DefineModel(); // scopeStr stays null
        DefineModel dmNull2 = new DefineModel(); // scopeStr stays null
        assertEquals("Hash codes must be equal when both scopeStr are null", dmNull1.hashCode(), dmNull2.hashCode());
    }
}
