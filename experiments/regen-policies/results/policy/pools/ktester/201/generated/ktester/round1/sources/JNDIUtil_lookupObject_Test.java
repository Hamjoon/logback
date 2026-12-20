package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupObject_Test {

    @Mock
    Context // mock of javax.naming.Context
    mockContext;

    // mock for static methods of JNDIUtil
    private MockedStatic<JNDIUtil> jndiUtilMock;

    @Mock
    Context // mock that throws NamingException on lookup
    mockContextThrowingNamingException;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock for all static methods of JNDIUtil.
        jndiUtilMock = mockStatic(JNDIUtil.class);
        // By default let the static security check do nothing (i.e. succeed).
        jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (jndiUtilMock != null) {
            jndiUtilMock.close();
        }
    }

    /**
     * Supplies the arguments for {@link #testLookupObjectExceptions(Context, String, String)}.
     *
     * @return a stream of {@link Arguments} containing:
     *         <ul>
     *           <li>the Context mock to use,</li>
     *           <li>the JNDI name,</li>
     *           <li>a description for the test case.</li>
     *         </ul>
     */
    private static Stream<Arguments> exceptionCases() {
        // The first case uses the regular mockContext but expects the static security check to fail.
        Arguments securityCheckFailure = Arguments.of(// Context (won't be used because security check throws first)
        // placeholder, will be replaced in test method with mockContext
        null, "invalidName", "The JNDI name does not start with the required java: namespace, causing jndiNameSecurityCheck to throw a NamingException.");
        // The second case uses a context whose lookup throws NamingException.
        Arguments lookupFailure = Arguments.of(// placeholder, will be replaced in test method with mockContextThrowingNamingException
        null, "java:comp/env/jdbc/MyDS", "The provided Context's lookup method throws a NamingException (e.g., name not bound), which should propagate from lookupObject.");
        // The placeholders are replaced inside the test method using the injected @Mock fields.
        return Stream.of(securityCheckFailure, lookupFailure);
    }

    @Test
    void shouldReturnNullWhenContextIsNull() throws NamingException {
        // GIVEN
        Context ctx = null;
        String name = "java:comp/env/someObject";
        // WHEN
        Object result = JNDIUtil.lookupObject(ctx, name);
        // THEN
        assertNull(result, "lookupObject should return null when the Context argument is null");
        // No interaction with the static security check is expected.
        jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(anyString()), never());
    }

    @Test
    void shouldReturnNullWhenNameIsNullOrBlank() throws NamingException {
        // GIVEN
        String[] invalidNames = { null, "", "   " };
        for (String name : invalidNames) {
            // WHEN
            Object result = JNDIUtil.lookupObject(mockContext, name);
            // THEN
            assertNull(result, "lookupObject should return null for name [" + name + "]");
        }
        // The security check must not be invoked for invalid names.
        jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(anyString()), never());
    }

    @Test
    void shouldLookupObjectWhenContextAndNameAreValid() throws NamingException {
        // GIVEN
        String validName = "java:comp/env/myObject";
        String expected = "myLookupResult";
        // stub the Context.lookup to return the expected object
        when(mockContext.lookup(validName)).thenReturn(expected);
        // WHEN
        Object actual = JNDIUtil.lookupObject(mockContext, validName);
        // THEN
        assertSame(expected, actual, "lookupObject should return the object obtained from Context.lookup");
        // verify that the security check was called exactly once with the supplied name
        jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(validName), times(1));
        // verify that Context.lookup was called with the same name
        verify(mockContext, times(1)).lookup(validName);
    }

    @Test
    void shouldPropagateNamingExceptionFromSecurityCheck() throws NamingException {
        // GIVEN
        String badName = "ldap://example.com/bad";
        NamingException exception = new NamingException("illegal JNDI name");
        // Make the static security check throw the exception
        jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(badName)).thenThrow(exception);
        // WHEN / THEN
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, badName), "lookupObject must propagate NamingException thrown by jndiNameSecurityCheck");
        assertSame(exception, thrown, "The propagated exception should be the same instance thrown by the security check");
        // No lookup on the context should have happened
        verifyNoInteractions(mockContext);
    }

    /**
     * Parameterized test that covers the two exception scenarios described in the JSON test case:
     * <ul>
     *   <li>Security‑check failure because the name does not start with the required {@code java:} namespace.</li>
     *   <li>Underlying {@link Context#lookup(String)} throws a {@link NamingException}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCases")
    void testLookupObjectExceptions(Context ctx, String name, String description) throws NamingException {
        // Arrange specific behaviour for each scenario
        if (ctx == mockContextThrowingNamingException) {
            // Simulate a Context.lookup that throws NamingException
            when(mockContextThrowingNamingException.lookup(name)).thenThrow(new NamingException("lookup failed"));
        } else {
            // For the security‑check failure case we configure the static mock to throw.
            jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(name)).thenThrow(new NamingException("invalid JNDI name"));
        }
        // Act & Assert
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(ctx, name), description);
        // Verify interactions based on the scenario
        jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
        if (ctx == mockContextThrowingNamingException) {
            // Context.lookup should have been invoked and then the exception propagated.
            verify(mockContextThrowingNamingException, times(1)).lookup(name);
        } else {
            // When the security check fails, Context.lookup must never be called.
            verifyNoInteractions(mockContext);
        }
    }
}
