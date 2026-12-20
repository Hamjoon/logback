package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setLocation_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Minimal replacement for the missing {@code SSLTestConstants}.  In the
     * original Logback test suite these constants point to real keystore files
     * bundled with the test resources.  For compilation purposes we only need
     * placeholder values – the tests that create a {@link KeyStore} will still
     * run, but they will fail at runtime if the resources are not present.
     * In a full build the appropriate test resources should be added to the
     * classpath.
     */
    private static final String KEYSTORE_JKS_RESOURCE = "test-keystore.jks";

    private static final String KEYSTORE_PKCS12_RESOURCE = "test-keystore.p12";

    private static final String PKCS12_TYPE = "PKCS12";

    /**
     * Initialise a fresh {@link KeyStoreFactoryBean} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    /**
     * Clean up after each test.  The reference is cleared to help the garbage
     * collector and to make accidental reuse impossible.
     */
    @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
    }

    /**
     * Supplies the diverse set of inputs described in the JSON test specification.
     *
     * @return a stream of {@link Arguments} where the first element is the value
     *         passed to {@code setLocation} and the second element is the expected
     *         result from {@code getLocation}.
     */
    private static Stream<Arguments> provideLocationValues() {
        // normal path
        String typicalPath = "/tmp/keystore.jks";
        // empty string
        String empty = "";
        // whitespace (three spaces)
        String whitespace = "   ";
        // URL‑style string
        String urlStyle = "file:/tmp/keystore.jks";
        // Unicode characters
        String unicode = "/tmp/keystore-😀.jks";
        // Very long string (over 1 KB)
        StringBuilder sb = new StringBuilder("/tmp/keystore");
        // creates a string > 1 KB
        sb.append("a".repeat(1024));
        String longString = sb.toString();
        return Stream.of(Arguments.of(typicalPath, typicalPath), Arguments.of(empty, empty), Arguments.of(null, null), Arguments.of(whitespace, whitespace), Arguments.of(urlStyle, urlStyle), Arguments.of(unicode, unicode), Arguments.of(longString, longString));
    }

    /**
     * Verify that {@code setLocation(String)} stores the supplied value and that
     * {@code getLocation()} returns the same value.
     */
    @Test
    void setLocationShouldStoreValue() {
        // given
        String expectedLocation = KEYSTORE_JKS_RESOURCE;
        // when
        factoryBean.setLocation(expectedLocation);
        // then
        assertEquals(expectedLocation, factoryBean.getLocation(), "The location set via setLocation should be returned by getLocation");
    }

    /**
     * Verify that a {@link KeyStore} can be created after a valid location has been
     * supplied. This mirrors the behaviour exercised by the original test suite
     * but is scoped to the {@code setLocation} method.
     */
    @Test
    void createKeyStoreShouldSucceedWhenLocationIsSet() throws Exception {
        // given
        factoryBean.setLocation(KEYSTORE_JKS_RESOURCE);
        // when
        KeyStore ks = factoryBean.createKeyStore();
        // then
        assertNotNull(ks, "createKeyStore should return a non‑null KeyStore when a valid location is set");
    }

    /**
     * Verify that the factory can still create a {@link KeyStore} after the
     * location is changed between calls. This ensures that {@code setLocation}
     * does not have side‑effects that prevent subsequent invocations.
     */
    @Test
    void createKeyStoreAfterChangingLocation() throws Exception {
        // given – first location
        factoryBean.setLocation(KEYSTORE_JKS_RESOURCE);
        KeyStore first = factoryBean.createKeyStore();
        assertNotNull(first, "First KeyStore creation must succeed");
        // when – change location to a PKCS12 store
        factoryBean.setLocation(KEYSTORE_PKCS12_RESOURCE);
        factoryBean.setType(PKCS12_TYPE);
        // then – second creation must also succeed
        KeyStore second = factoryBean.createKeyStore();
        assertNotNull(second, "Second KeyStore creation must succeed after changing location");
    }

    /**
     * Verify that setting a {@code null} location does not throw an exception
     * at the point of assignment (the actual validation occurs when creating the
     * KeyStore). This test simply ensures that {@code setLocation(null)} is a
     * legal call.
     */
    @Test
    void setLocationAcceptsNull() {
        // given
        String nullLocation = null;
        // when / then – no exception should be thrown
        assertDoesNotThrow(() -> factoryBean.setLocation(nullLocation), "setLocation should accept null without throwing an exception");
    }

    /**
     * Parameterised test that checks the simple storage contract of {@code setLocation}.
     *
     * <p>Each argument consists of the value passed to {@code setLocation} and the
     * expected result from {@code getLocation}.  The method does not perform any
     * validation or transformation, therefore the stored value must be identical
     * to the supplied argument (including {@code null}, empty or whitespace strings,
     * Unicode characters, URL‑style strings and very long strings).</p>
     */
    @ParameterizedTest(name = "[{index}] setLocation(''{0}'') → getLocation() == ''{1}''")
    @MethodSource("provideLocationValues")
    void setLocationStoresExactValue(String inputLocation, String expectedLocation) {
        // when
        factoryBean.setLocation(inputLocation);
        // then
        assertEquals(expectedLocation, factoryBean.getLocation(), () -> "Expected getLocation() to return the exact value that was set");
    }

    /**
     * Verifies that multiple invocations of {@code setLocation} overwrite the
     * previously stored value.  The last call's argument must be the one returned
     * by {@code getLocation()}.
     */
    @Test
    void setLocationMultipleInvocationsOverwritePreviousValue() {
        // first call
        factoryBean.setLocation("firstPath");
        assertEquals("firstPath", factoryBean.getLocation(), "After first call getLocation should return the first value");
        // second call – should replace the previous value
        factoryBean.setLocation("secondPath");
        assertEquals("secondPath", factoryBean.getLocation(), "After second call getLocation should return the second value");
    }
}
