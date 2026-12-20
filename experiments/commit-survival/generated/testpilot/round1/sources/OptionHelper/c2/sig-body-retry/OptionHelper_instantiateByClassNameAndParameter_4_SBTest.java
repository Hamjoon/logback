package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_SBTest {

    /** Simple super‑type used for the test classes. */
    public static interface MySuper {}

    /** Class with a public no‑arg constructor. */
    public static class NoArg implements MySuper {
        public NoArg() {}
    }

    /** Class with a public constructor that takes a single String argument. */
    public static class WithParam implements MySuper {
        final String value;
        public WithParam(String v) { this.value = v; }
    }

    /** Class that does NOT implement MySuper – used to trigger IncompatibleClassException. */
    public static class NotSuper {}

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 1. No‑arg constructor path (type == null)
        Object noArgInstance = OptionHelper.instantiateByClassNameAndParameter(
                NoArg.class.getName(),
                MySuper.class,
                cl,
                null,
                null);
        assertTrue("Instance should be of type NoArg", noArgInstance instanceof NoArg);

        // 2. Parameterised constructor path (type != null)
        String param = "expectedValue";
        Object withParamInstance = OptionHelper.instantiateByClassNameAndParameter(
                WithParam.class.getName(),
                MySuper.class,
                cl,
                String.class,
                param);
        assertTrue("Instance should be of type WithParam", withParamInstance instanceof WithParam);
        assertEquals("Constructor argument should be stored correctly",
                param, ((WithParam) withParamInstance).value);

        // 3. Null className should raise NullPointerException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    null,
                    MySuper.class,
                    cl,
                    null,
                    null);
            fail("Expected NullPointerException for null className");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Incompatible class (does not extend/implement the supplied superClass)
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    NotSuper.class.getName(),
                    MySuper.class,
                    cl,
                    null,
                    null);
            fail("Expected IncompatibleClassException for class not assignable to superClass");
        } catch (IncompatibleClassException expected) {
            // expected
        }

        // 5. Non‑existent class should raise DynamicClassLoadingException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    "com.nonexistent.FooBar",
                    MySuper.class,
                    cl,
                    null,
                    null);
            fail("Expected DynamicClassLoadingException for unknown class name");
        } catch (DynamicClassLoadingException expected) {
            // expected
        }
    }
}
