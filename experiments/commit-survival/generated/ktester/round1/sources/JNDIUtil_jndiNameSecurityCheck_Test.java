package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import javax.naming.NamingException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static ch.qos.logback.core.CoreConstants.JNDI_JAVA_NAMESPACE;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_jndiNameSecurityCheck_Test {

    /**
     * Supplies the collection of valid names taken from the JSON test data.
     */
    static Stream<Arguments> validNames() {
        return Stream.of(// Typical JNDI name that starts with the required 'java:' namespace
        Arguments.of("java:comp/env/jdbc/MyDB"), // Name is exactly the namespace string
        Arguments.of("java:"), // Name starts with the required prefix and contains only ASCII characters
        Arguments.of("java:/my/resource"), // Name starts with the required prefix and contains Unicode characters after the prefix
        Arguments.of("java:myResource"), // Edge case where the name is exactly the namespace with no additional path (duplicate entry kept for completeness)
        Arguments.of("java:资源/测试"), // Very long name that still begins with the required prefix
        Arguments.of("java:very/long/path/with/many/segments/that/continues/for/a/while/just/to/test/performance"));
    }

    /**
     * Supplies the collection of invalid names taken from the JSON test data.
     */
    static Stream<Arguments> invalidNames() {
        return Stream.of(// Name starts with a different namespace
        Arguments.of("jndi:comp/env/jdbc/MyDB"), // Missing colon after 'java' (case-sensitive)
        Arguments.of("java"), // Empty string
        Arguments.of(""), // Leading whitespace prevents the prefix from matching exactly
        Arguments.of(" java:comp/env"), // Uppercase prefix does not match (case-sensitive)
        Arguments.of("JAVA:comp/env"));
    }

    /**
     * A valid JNDI name that starts with the required {@code java:} namespace
     * must not cause an exception.
     */
    @Test
    void shouldAcceptValidJavaNamespace() throws NamingException {
        // given
        String validName = JNDI_JAVA_NAMESPACE + "comp/env/jdbc/MyDS";
        // when / then
        assertDoesNotThrow(() -> JNDIUtil.jndiNameSecurityCheck(validName));
    }

    /**
     * An invalid JNDI name (does not start with {@code java:}) must trigger a
     * {@link NamingException} whose message starts with {@link JNDIUtil#RESTRICTION_MSG}.
     */
    @Test
    void shouldRejectInvalidNamespace() {
        // given
        String invalidName = "ldap://example.com/resource";
        // when
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.jndiNameSecurityCheck(invalidName));
        // then
        String expectedPrefix = JNDIUtil.RESTRICTION_MSG;
        assertTrue(thrown.getMessage().startsWith(expectedPrefix), () -> "Exception message should start with '" + expectedPrefix + "' but was: " + thrown.getMessage());
        assertTrue(thrown.getMessage().contains(invalidName), () -> "Exception message should contain the offending name '" + invalidName + "'");
    }

    /**
     * The method does not guard against {@code null} arguments; invoking it
     * with {@code null} should result in a {@link NullPointerException} because
     * {@code String#startsWith} is called on a {@code null} reference.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenNameIsNull() {
        assertThrows(NullPointerException.class, () -> JNDIUtil.jndiNameSecurityCheck(null), "Passing null should result in NullPointerException");
    }

    /**
     * Sanity check that the restriction message constant contains the expected
     * prefix. This protects the test suite from future changes to the constant
     * that could otherwise make the message‑based assertions flaky.
     */
    @Test
    void restrictionMessageShouldContainNamespacePrefix() {
        String expectedPrefix = "JNDI name must start with " + JNDI_JAVA_NAMESPACE + " but was ";
        assertTrue(JNDIUtil.RESTRICTION_MSG.startsWith(expectedPrefix), () -> "RESTRICTION_MSG should start with '" + expectedPrefix + "'");
    }
}
