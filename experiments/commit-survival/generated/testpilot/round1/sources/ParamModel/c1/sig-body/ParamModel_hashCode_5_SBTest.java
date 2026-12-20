package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ParamModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Two ParamModel instances with the same value should have identical hash codes
        ParamModel p1 = new ParamModel();
        p1.setValue("sameValue");
        ParamModel p2 = new ParamModel();
        p2.setValue("sameValue");

        assertThat(p1.hashCode(), Matchers.equalTo(p2.hashCode()));

        // Changing the value should (very likely) change the hash code
        ParamModel p3 = new ParamModel();
        p3.setValue("differentValue");

        assertThat(p1.hashCode(), Matchers.not(Matchers.equalTo(p3.hashCode())));

        // Hash code must be consistent across multiple invocations on the same object
        int firstCall = p1.hashCode();
        int secondCall = p1.hashCode();
        assertEquals(firstCall, secondCall);
    }
}
