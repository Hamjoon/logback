package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ParamModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two instances that should be equal
        ParamModel p1 = new ParamModel();
        ParamModel p2 = new ParamModel();

        // Try to initialise them with the same state using reflection
        // (ParamModel may not expose public setters; reflection works for both cases)
        try {
            java.lang.reflect.Method setName = ParamModel.class.getMethod("setName", String.class);
            java.lang.reflect.Method setValue = ParamModel.class.getMethod("setValue", String.class);
            setName.invoke(p1, "myName");
            setValue.invoke(p1, "myValue");
            setName.invoke(p2, "myName");
            setValue.invoke(p2, "myValue");
        } catch (NoSuchMethodException ignored) {
            // If the setters do not exist, the objects remain in their default state.
        } catch (Exception e) {
            // Any other reflection problem should not stop the test.
            fail("Reflection failed while setting up test objects: " + e);
        }

        // 1. hashCode must be consistent for the same object
        int firstHash = p1.hashCode();
        int secondHash = p1.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstHash, secondHash);

        // 2. Equal objects must have the same hashCode
        assertEquals("Objects with identical state should be equal", p1, p2);
        assertEquals("Equal objects must have identical hashCode values", p1.hashCode(), p2.hashCode());

        // 3. Objects with different state should (very likely) have different hashCodes
        ParamModel p3 = new ParamModel();
        try {
            java.lang.reflect.Method setName = ParamModel.class.getMethod("setName", String.class);
            setName.invoke(p3, "differentName");
        } catch (Exception ignored) {
            // If we cannot set a different state, we simply skip this part of the assertion.
        }
        // The hashCode contract does not require inequality, but a mismatch is a good sanity check.
        assertThat("Objects with different state should usually have different hashCodes",
                p3.hashCode(), Matchers.not(Matchers.equalTo(p1.hashCode())));
    }
}
