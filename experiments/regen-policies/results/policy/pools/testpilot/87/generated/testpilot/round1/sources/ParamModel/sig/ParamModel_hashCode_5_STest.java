package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ParamModel#hashCode()}.
 */
public class ParamModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two ParamModel instances with identical state
        ParamModel paramA = new ParamModel();
        paramA.setName("testName");
        paramA.setValue("testValue");

        ParamModel paramB = new ParamModel();
        paramB.setName("testName");
        paramB.setValue("testValue");

        // Hash codes must be equal for equal objects
        assertEquals("Hash codes should be equal for objects with same state",
                paramA.hashCode(), paramB.hashCode());

        // Consistency: multiple invocations must return the same value
        int firstCall = paramA.hashCode();
        int secondCall = paramA.hashCode();
        assertEquals("hashCode should be consistent across multiple calls",
                firstCall, secondCall);

        // Change one field and verify that the hash code changes
        ParamModel paramC = new ParamModel();
        paramC.setName("differentName");
        paramC.setValue("testValue");

        // It is highly probable (though not guaranteed) that the hash codes differ
        // when the internal state differs. We assert that they are not equal
        // to catch obvious implementation errors.
        assertNotEquals("Hash codes should differ when the name differs",
                paramA.hashCode(), paramC.hashCode());

        // Also verify that a null name/value does not cause NPE and still yields a hash code
        ParamModel paramD = new ParamModel();
        paramD.setName(null);
        paramD.setValue(null);
        // No exception should be thrown and a hash code should be produced
        int hashWithNulls = paramD.hashCode();
        // The hash code should be a deterministic int (any int is acceptable)
        assertThat("Hash code with null fields should be an int", hashWithNulls, Matchers.instanceOf(Integer.class));
    }
}
