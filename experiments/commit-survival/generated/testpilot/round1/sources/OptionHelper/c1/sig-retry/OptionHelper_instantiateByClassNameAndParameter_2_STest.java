package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_instantiateByClassNameAndParameter_2_STest {

    // Simple class with a single‑String constructor used for the successful case
    public static class StringCtor {
        private final String value;

        public StringCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    // Class that does NOT have a constructor matching the supplied parameter type
    public static class NoStringCtor {
        public NoStringCtor() {
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() {
        // ---------- SUCCESS CASE ----------
        try {
            Object obj = OptionHelper.instantiateByClassNameAndParameter(
                    StringCtor.class.getName(),
                    Object.class,
                    (Context) null,
                    String.class,
                    "hello world");

            assertNotNull("Object should not be null", obj);
            assertThat("Object should be instance of StringCtor", obj, instanceOf(StringCtor.class));

            StringCtor sc = (StringCtor) obj;
            assertEquals("Constructor argument should be stored", "hello world", sc.getValue());
        } catch (Exception e) {
            fail("Unexpected exception in success case: " + e);
        }

        // ---------- DYNAMIC CLASS LOADING FAILURE ----------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    "non.existent.ClassName",
                    Object.class,
                    (Context) null,
                    String.class,
                    "param");
            fail("Expected OptionHelperException for non‑existent class");
        } catch (OptionHelper.OptionHelperException e) {
            // expected – verify that the message mentions the missing class name
            assertThat(e.getMessage(), containsString("non.existent.ClassName"));
        } catch (Exception e) {
            fail("Expected OptionHelperException but got: " + e);
        }

        // ---------- INCOMPATIBLE CLASS FAILURE ----------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    NoStringCtor.class.getName(),
                    Object.class,
                    (Context) null,
                    String.class,
                    "param");
            fail("Expected OptionHelperException for missing matching constructor");
        } catch (OptionHelper.OptionHelperException e) {
            // expected – verify that the message mentions the class with the incompatible constructor
            assertThat(e.getMessage(), containsString(NoStringCtor.class.getName()));
        } catch (Exception e) {
            fail("Expected OptionHelperException but got: " + e);
        }
    }
}
