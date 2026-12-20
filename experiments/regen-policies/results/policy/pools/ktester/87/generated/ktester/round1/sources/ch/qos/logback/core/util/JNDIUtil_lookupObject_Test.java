package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupObject_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    private static Stream<Arguments> nullOrEmptyNameProvider() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""), Arguments.of("   "));
    }

    private static Stream<Arguments> validNameProvider() {
        return Stream.of(Arguments.of("java:comp/env/jdbc/MyDS", "mockObject"), Arguments.of("java:global/myApp/resource", "anotherMockObject"), Arguments.of("java:comp", "mockObjectForExactNamespace"), Arguments.of("java:comp/env/jdbc/MyDS?type=sql", "mockObjectWithQueryParam"));
    }

    @Test
    void lookupObject_nullContext_returnsNull() throws NamingException {
        // GIVEN
        Context ctx = null;
        String name = "java:comp/env/someObject";
        // WHEN
        Object result = JNDIUtil.lookupObject(ctx, name);
        // THEN
        assertNull(result, "lookupObject should return null when the Context argument is null");
    }

//     @Test
//     void lookupObject_nullOrEmptyName_returnsNull() throws NamingException {
//         // GIVEN a valid mock context (the context must never be touched)
//         // WHEN
//         Object result = JNDIUtil.lookupObject(mockContext, name);
//         // THEN
//         assertNull(result, "lookupObject should return null for name: [" + name + "]");
//         // verify that no lookup was attempted
//         verifyNoInteractions(mockContext);
//     }

    @Test
    void lookupObject_invalidNamespace_throwsNamingException() {
        String illegalName = "invalid:name";
        // Mock the static security‑check to throw for this particular name.
        try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
            mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(illegalName)).thenThrow(new NamingException(JNDIUtil.RESTRICTION_MSG + illegalName));
            // WHEN / THEN
            NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, illegalName), "lookupObject should throw NamingException for an illegal namespace");
            assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "Exception message should start with RESTRICTION_MSG");
            // Ensure that the context's lookup was never invoked.
            verifyNoInteractions(mockContext);
        }
    }

//     @Test
//     void lookupObject_validName_delegatesToContextLookup() throws NamingException {
//         // Stub the static security‑check to do nothing for any name (i.e. pass).
//         try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
//             mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
//             // Configure the mock context.
//             when(mockContext.lookup(validName)).thenReturn(expectedObject);
//             // WHEN
//             Object actual = JNDIUtil.lookupObject(mockContext, validName);
//             // THEN
//             assertEquals(expectedObject, actual, "lookupObject must return the object provided by Context.lookup");
//             verify(mockContext, times(1)).lookup(validName);
//         }
//     }

    @Test
    void lookupObject_validName_contextLookupThrowsNamingException_propagatesException() throws NamingException {
        // GIVEN
        String validName = "java:comp/env/failingObject";
        NamingException cause = new NamingException("simulated lookup failure");
        when(mockContext.lookup(validName)).thenThrow(cause);
        // WHEN / THEN
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, validName), "lookupObject must propagate NamingException thrown by Context.lookup");
        assertSame(cause, thrown, "The thrown exception should be the same instance that Context.lookup produced");
    }

    /**
     * Context.lookup throws a {@link NamingException} – it must be propagated unchanged.
     */
    @Test
    void lookupObject_contextLookupThrowsNamingException_propagatesException() throws NamingException {
        String validName = "java:comp/env/failingObject";
        NamingException cause = new NamingException("simulated lookup failure");
        // Security check passes (real implementation or stubbed as no‑op)
        try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
            mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
            when(mockContext.lookup(validName)).thenThrow(cause);
            // WHEN / THEN
            NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, validName), "lookupObject must propagate NamingException thrown by Context.lookup");
            assertSame(cause, thrown, "The thrown exception should be the same instance that Context.lookup produced");
        }
    }

    /**
     * Context.lookup returns {@code null} – the method should simply return {@code null}.
     */
    @Test
    void lookupObject_contextLookupReturnsNull_returnsNull() throws NamingException {
        String validName = "java:comp/env/jdbc/MyDS";
        try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
            mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
            when(mockContext.lookup(validName)).thenReturn(null);
            Object result = JNDIUtil.lookupObject(mockContext, validName);
            assertNull(result, "lookupObject should return null when Context.lookup returns null");
        }
    }

    /**
     * Name with leading/trailing spaces – security check fails, resulting in a NamingException.
     */
    @Test
    void lookupObject_nameWithLeadingTrailingSpaces_throwsNamingException() {
        String nameWithSpaces = "  java:comp/env/jdbc/MyDS  ";
        try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
            // Simulate the real check failing because of the spaces.
            mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(nameWithSpaces)).thenThrow(new NamingException(JNDIUtil.RESTRICTION_MSG + nameWithSpaces));
            NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, nameWithSpaces), "lookupObject should throw NamingException for a name with leading/trailing spaces");
            assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
            verifyNoInteractions(mockContext);
        }
    }

    /**
     * Context.lookup throws an unchecked exception – it must be propagated unchanged.
     */
    @Test
    void lookupObject_contextLookupRuntimeException_propagatesRuntimeException() {
        String validName = "java:comp/env/jdbc/MyDS";
        IllegalArgumentException cause = new IllegalArgumentException("illegal argument");
        try (MockedStatic<JNDIUtil> mocked = mockStatic(JNDIUtil.class)) {
            mocked.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
            when(mockContext.lookup(validName)).thenThrow(cause);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> JNDIUtil.lookupObject(mockContext, validName), "lookupObject must propagate unchecked exceptions from Context.lookup");
            assertSame(cause, thrown, "The thrown exception should be the same instance that Context.lookup produced");
        }
    }

    /**
     * Null Context and Null Name – short‑circuit on the null Context check.
     */
    @Test
    void lookupObject_nullContextAndNullName_returnsNull() throws NamingException {
        // Both arguments are null.
        Object result = JNDIUtil.lookupObject(null, null);
        assertNull(result, "When both Context and name are null, lookupObject should return null");
    }
}