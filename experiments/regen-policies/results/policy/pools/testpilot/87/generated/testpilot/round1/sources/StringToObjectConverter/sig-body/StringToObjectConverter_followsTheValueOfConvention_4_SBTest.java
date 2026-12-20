package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_followsTheValueOfConvention_4_SBTest {

    // -------------------------------------------------------------------------
    // Helper classes used to exercise the convention logic
    // -------------------------------------------------------------------------

    /** Class that correctly follows the convention: a public static valueOf(String). */
    public static class ClassWithStaticValueOf {
        public static ClassWithStaticValueOf valueOf(String s) {
            return new ClassWithStaticValueOf();
        }
    }

    /** Class that has a static valueOf method but also an instance overload. */
    public static class ClassWithStaticValueOfAndInstanceOverload {
        public static ClassWithStaticValueOfAndInstanceOverload valueOf(String s) {
            return new ClassWithStaticValueOfAndInstanceOverload();
        }

        // instance method with the same name – should not affect the result
        public ClassWithStaticValueOfAndInstanceOverload valueOf() {
            return this;
        }
    }

    /** Class that defines a valueOf method that is *not* static. */
    public static class ClassWithNonStaticValueOf {
        public ClassWithNonStaticValueOf valueOf(String s) {
            return this;
        }
    }

    /** Class that does not define any valueOf method. */
    public static class ClassWithoutValueOf {
        // empty on purpose
    }

    /** Class that defines a static valueOf method with an incompatible signature. */
    public static class ClassWithStaticValueOfWrongSignature {
        public static int valueOf(int i) {
            return i;
        }
    }

    // -------------------------------------------------------------------------
    // The single test method exercising all the above scenarios
    // -------------------------------------------------------------------------

    @Test
    public void testFollowsTheValueOfConvention() {
        // Positive cases – should return true
        assertTrue("Class with proper static valueOf should follow convention",
                StringToObjectConverter.followsTheValueOfConvention(ClassWithStaticValueOf.class));

        assertTrue("Class with static valueOf and an instance overload should still follow convention",
                StringToObjectConverter.followsTheValueOfConvention(ClassWithStaticValueOfAndInstanceOverload.class));

        // Negative cases – should return false
        assertFalse("Class with only an instance valueOf should NOT follow convention",
                StringToObjectConverter.followsTheValueOfConvention(ClassWithNonStaticValueOf.class));

        assertFalse("Class without any valueOf method should NOT follow convention",
                StringToObjectConverter.followsTheValueOfConvention(ClassWithoutValueOf.class));

        assertFalse("Class with static valueOf but wrong signature should NOT follow convention",
                StringToObjectConverter.followsTheValueOfConvention(ClassWithStaticValueOfWrongSignature.class));
    }
}
