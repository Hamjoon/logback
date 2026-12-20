package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;

public class Parser_expectNotNull_3_SBTest {

    @Test
    public void testExpectNotNull() throws Exception {
        // Parser requires a list of tokens – an empty list is sufficient for this test
        Parser parser = new Parser(Collections.emptyList());

        // Locate the expectNotNull method (it may be package‑private or private)
        Method expectMethod = null;
        for (Method m : Parser.class.getDeclaredMethods()) {
            if ("expectNotNull".equals(m.getName()) && m.getParameterCount() == 2) {
                expectMethod = m;
                break;
            }
        }
        assertNotNull("expectNotNull method not found", expectMethod);
        expectMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) Non‑null token – should NOT throw any exception
        // --------------------------------------------------------------------
        Object dummyToken = new Object(); // any non‑null object works
        try {
            expectMethod.invoke(parser, dummyToken, "anyToken");
        } catch (InvocationTargetException ite) {
            // The underlying method threw an exception – this is a test failure
            fail("Unexpected exception for a non‑null token: " + ite.getTargetException());
        }

        // --------------------------------------------------------------------
        // 2) Null token – should throw IllegalArgumentException with the expected message
        // --------------------------------------------------------------------
        try {
            expectMethod.invoke(parser, null, "myExpectedToken");
            fail("Expected IllegalArgumentException was not thrown");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getTargetException();
            assertTrue("Expected IllegalArgumentException", cause instanceof IllegalArgumentException);
            assertEquals(
                "All tokens consumed but was expecting \"myExpectedToken\"",
                cause.getMessage()
            );
        }
    }
}
