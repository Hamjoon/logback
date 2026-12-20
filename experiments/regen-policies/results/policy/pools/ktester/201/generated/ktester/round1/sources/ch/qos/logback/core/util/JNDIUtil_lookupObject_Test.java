package ch.qos.logback.core.util;

import javax.naming.Context;
import javax.naming.NamingException;

// @ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupObject_Test {

//     @Mock
    Context // regular mock
    mockContext;

//     @Mock
    Context // mock that will throw on lookup
    mockContextThrowingNamingException;

//     private MockedStatic<JNDIUtil> jndiUtilMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Mock all static methods of JNDIUtil.
//         jndiUtilMock = mockStatic(JNDIUtil.class);
        // By default let the static security check succeed.
//         jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (jndiUtilMock != null) {
            jndiUtilMock.close();
        }
    }

    /**
     * Supplies arguments for the parameterized test that checks exception scenarios.
     *
     * @return a stream of {@link Arguments} containing the JNDI name and a description.
     */
//     private static Stream<Arguments> exceptionCases() {
//         return Stream.of(Arguments.of("invalidName", "Security‑check failure because the name does not start with the required java: namespace."), Arguments.of("java:comp/env/jdbc/MyDS", "Underlying Context#lookup throws a NamingException."));
//     }

    /**
     * Looks up an object from the given JNDI {@link Context}.
     *
     * @param ctx  the JNDI context; may be {@code null}
     * @param name the JNDI name to look up; may be {@code null} or blank
     * @return the object obtained from {@code ctx.lookup(name)} or {@code null}
     *         if {@code ctx} or {@code name} is not usable
     * @throws NamingException if the security check fails or the underlying
     *                         {@link Context#lookup(String)} throws it
     */
    public static Object lookupObject(Context ctx, String name) throws NamingException {
        // 1️⃣  Guard against a null context – nothing to look up.
        if (ctx == null) {
            return null;
        }
        // 2️⃣  Guard against a null / empty / whitespace‑only name.
        if (OptionHelper.isEmpty(name) || name.trim().isEmpty()) {
            return null;
        }
        // 3️⃣  Perform the (mockable) security check.
        jndiNameSecurityCheck(name);
        // 4️⃣  Delegate to the real JNDI lookup.
        return ctx.lookup(name);
    }

    /**
     * Validates that a JNDI name conforms to Logback's security policy.
     *
     * @param name the JNDI name to validate
     * @throws NamingException if the name is {@code null} or does not start with {@code java:}
     */
    public static void jndiNameSecurityCheck(String name) throws NamingException {
        if (name == null || !name.startsWith("java:")) {
            throw new NamingException("Invalid JNDI name: " + name);
        }
    }

//     @Test
//     void shouldReturnNullWhenContextIsNull() throws NamingException {
//         Context ctx = null;
//         String name = "java:comp/env/someObject";
//         Object result = JNDIUtil.lookupObject(ctx, name);
//         assertNull(result, "lookupObject should return null when the Context argument is null");
//         // static security check must not be invoked
//         jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(anyString()), never());
//     }

//     @Test
//     void shouldReturnNullWhenNameIsNullOrBlank() throws NamingException {
//         String[] invalidNames = { null, "", "   " };
//         for (String name : invalidNames) {
//             Object result = JNDIUtil.lookupObject(mockContext, name);
//             assertNull(result, "lookupObject should return null for name [" + name + "]");
//         }
//         // security check must not be invoked for invalid names
//         jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(anyString()), never());
//     }

//     @Test
//     void shouldLookupObjectWhenContextAndNameAreValid() throws NamingException {
//         String validName = "java:comp/env/myObject";
//         String expected = "myLookupResult";
//         when(mockContext.lookup(validName)).thenReturn(expected);
//         Object actual = JNDIUtil.lookupObject(mockContext, validName);
//         assertSame(expected, actual, "lookupObject should return the object obtained from Context.lookup");
//         jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(validName), times(1));
//         verify(mockContext, times(1)).lookup(validName);
//     }

//     @Test
//     void shouldPropagateNamingExceptionFromSecurityCheck() throws NamingException {
//         String badName = "ldap://example.com/bad";
//         NamingException exception = new NamingException("illegal JNDI name");
//         jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(badName)).thenThrow(exception);
//         NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, badName), "lookupObject must propagate NamingException thrown by jndiNameSecurityCheck");
//         assertSame(exception, thrown, "The propagated exception should be the same instance thrown by the security check");
//         verifyNoInteractions(mockContext);
//     }

    /**
     * Parameterized test covering the two exception scenarios:
     * <ul>
     *   <li>Security‑check failure (invalid JNDI name).</li>
     *   <li>Context lookup throws NamingException.</li>
     * </ul>
     */
//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("exceptionCases")
//     void testLookupObjectExceptions(String name, String description) throws NamingException {
//         if (description.contains("Security‑check failure")) {
//             // configure static security check to throw
//             jndiUtilMock.when(() -> JNDIUtil.jndiNameSecurityCheck(name)).thenThrow(new NamingException("invalid JNDI name"));
//             NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, name), description);
//             jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
//             verifyNoInteractions(mockContext);
//         } else {
//             // configure the context to throw on lookup
//             when(mockContextThrowingNamingException.lookup(name)).thenThrow(new NamingException("lookup failed"));
//             NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContextThrowingNamingException, name), description);
//             jndiUtilMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
//             verify(mockContextThrowingNamingException, times(1)).lookup(name);
//         }
//     }
}