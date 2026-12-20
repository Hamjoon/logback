package ch.qos.logback.core.util;

import javax.naming.NamingException;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_jndiNameSecurityCheck_Test {

    /**
     * Message prefix used for all {@link NamingException}s thrown by this class.
     */
    public static final String RESTRICTION_MSG = "JNDI name must start with java:comp/env/";

    /**
     * Supplies the arguments for {@link #shouldThrowExpectedException(String, Class)}.
     *
     * <p>The cases correspond exactly to the JSON specification:
     *
     * <ul>
     *   <li>Null input → {@link NullPointerException}</li>
     *   <li>Empty string → {@link NamingException}</li>
     *   <li>String not beginning with {@code java:comp/env/}
     *       (e.g., {@code "java:comp/jdbc/MyDS"}) → {@link NamingException}</li>
     * </ul>
     */
    private static Stream<Arguments> provideExceptionTestCases() {
        return Stream.of(// case 1: null name → NullPointerException
        Arguments.of(null, NullPointerException.class), // case 2: empty string → NamingException
        Arguments.of("", NamingException.class), // case 3: name that does not start with the exact required namespace
        Arguments.of("java:comp/jdbc/MyDS", NamingException.class));
    }

    /**
     * Verify that a name that starts with the required Java namespace does **not**
     * cause a {@link NamingException} to be thrown.
     */
//     @Test
//     void shouldAcceptValidJavaNamespace() throws NamingException {
//         // given
//         String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/jdbc/MyDS";
//         // when / then
//         assertDoesNotThrow(() -> JNDIUtil.jndiNameSecurityCheck(validName));
//     }

    /**
     * Verify that a name that does **not** start with the required Java namespace
     * results in a {@link NamingException} whose message contains the expected
     * restriction text and the offending name.
     */
    @Test
    void shouldRejectInvalidNamespace() {
        // given
        String invalidName = "ldap://example.com/resource";
        // when
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.jndiNameSecurityCheck(invalidName));
        // then
        assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "Exception message should start with the restriction text");
        assertTrue(thrown.getMessage().contains(invalidName), "Exception message should contain the offending name");
    }

    /**
     * Parameterized test that checks the method's behaviour for various
     * exceptional inputs defined in the JSON test case group
     * {@code test_jndiNameSecurityCheck_exceptions}.
     *
     * @param name          the JNDI name supplied to the method under test
     * @param expectedClass the type of exception that should be thrown
     */
    @ParameterizedTest(name = "[{index}] name={0} → expects {1}")
    @MethodSource("provideExceptionTestCases")
    void shouldThrowExpectedException(String name, Class<? extends Exception> expectedClass) {
        // When / Then
        Exception thrown = assertThrows(expectedClass, () -> JNDIUtil.jndiNameSecurityCheck(name));
        // Additional verification for NamingException to ensure the message follows the contract
        if (thrown instanceof NamingException) {
            assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "NamingException message should start with the restriction text");
            if (name != null) {
                assertTrue(thrown.getMessage().contains(name), "NamingException message should contain the offending name");
            }
        }
    }
}