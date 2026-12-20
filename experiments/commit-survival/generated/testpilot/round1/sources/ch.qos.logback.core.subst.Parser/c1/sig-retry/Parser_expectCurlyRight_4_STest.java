package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 */
public class Parser_expectCurlyRight_4_STest {

    @Test
    public void testExpectCurlyRight() throws Exception {
        // Arrange: create a Parser with an empty token list (the pattern is irrelevant for this test)
        @SuppressWarnings("unchecked")
        List tokenList = Collections.emptyList(); // raw list to avoid generic type issues
        Parser parser = new Parser(tokenList);

        // Obtain the (non‑public) Token class via reflection
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.subst.Parser$Token");

        // Create a mock Token that does NOT represent a right curly brace
        Object token = Mockito.mock(tokenClass);

        // Locate the package‑private expectCurlyRight method
        Method expectMethod = Parser.class.getDeclaredMethod("expectCurlyRight", tokenClass);
        expectMethod.setAccessible(true);

        // Act & Assert: expect a ScanException because the token is not a right curly brace
        try {
            expectMethod.invoke(parser, token);
            fail("Expected ScanException to be thrown because token is not a right curly brace");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Expected cause to be ScanException", cause instanceof ScanException);
            String msg = cause.getMessage();
            assertThat(msg, Matchers.containsString("Expected"));
            assertThat(msg, Matchers.containsString("}"));
        }
    }
}
