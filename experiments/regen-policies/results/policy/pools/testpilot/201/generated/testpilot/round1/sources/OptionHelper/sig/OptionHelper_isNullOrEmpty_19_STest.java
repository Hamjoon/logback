// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.util.OptionHelper
// final public static boolean isNullOrEmpty(Object[] array)
public class OptionHelper_isNullOrEmpty_19_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        Object[] nullArray = null;
        assertTrue("null array must be reported as null or empty", OptionHelper.isNullOrEmpty(nullArray));

        // empty array should be considered null or empty
        Object[] emptyArray = new Object[0];
        assertTrue("empty array must be reported as null or empty", OptionHelper.isNullOrEmpty(emptyArray));

        // array with a single null element is NOT empty (length == 1)
        Object[] singleNull = new Object[]{null};
        assertFalse("array with one null element must NOT be reported as null or empty", OptionHelper.isNullOrEmpty(singleNull));

        // array with non‑null elements is also NOT empty
        Object[] nonEmpty = new Object[]{"a", "b"};
        assertFalse("non‑empty array must NOT be reported as null or empty", OptionHelper.isNullOrEmpty(nonEmpty));
    }
}
