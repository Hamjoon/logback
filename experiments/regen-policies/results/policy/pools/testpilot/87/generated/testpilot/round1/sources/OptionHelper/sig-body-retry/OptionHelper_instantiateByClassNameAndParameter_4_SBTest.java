package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_SBTest {

    // Simple hierarchy for testing
    public static class MyBase { }

    public static class MyDefault extends MyBase {
        public MyDefault() { }
    }

    public static class MyWithParam extends MyBase {
        private final String value;
        public MyWithParam(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }
    }

    public static class NotRelated { }

    @Test
    public void testInstantiateByClassNameAndParameter() throws IncompatibleClassException, DynamicClassLoadingException {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // 1. Successful instantiation using default constructor (type == null)
        Object defaultInst = OptionHelper.instantiateByClassNameAndParameter(
                MyDefault.class.getName(),
                MyBase.class,
                cl,
                null,
                null);
        assertNotNull("Default instance should not be null", defaultInst);
        assertTrue("Instance should be of type MyDefault", defaultInst instanceof MyDefault);

        // 2. Successful instantiation using constructor with a parameter
        String param = "testValue";
        Object paramInst = OptionHelper.instantiateByClassNameAndParameter(
                MyWithParam.class.getName(),
                MyBase.class,
                cl,
                String.class,
                param);
        assertNotNull("Param instance should not be null", paramInst);
        assertTrue("Instance should be of type MyWithParam", paramInst instanceof MyWithParam);
        assertEquals("Constructor parameter should be set correctly",
                param, ((MyWithParam) paramInst).getValue());

        // 3. Null className should throw NullPointerException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    null,
                    MyBase.class,
                    cl,
                    null,
                    null);
            fail("Expected NullPointerException for null className");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Incompatible class should throw IncompatibleClassException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    NotRelated.class.getName(),
                    MyBase.class,
                    cl,
                    null,
                    null);
            fail("Expected IncompatibleClassException for incompatible class");
        } catch (IncompatibleClassException expected) {
            // expected
        }

        // 5. Non‑existent class should throw DynamicClassLoadingException
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    "non.existent.ClassName",
                    MyBase.class,
                    cl,
                    null,
                    null);
            fail("Expected DynamicClassLoadingException for unknown class");
        } catch (DynamicClassLoadingException expected) {
            // expected
        }
    }
}
