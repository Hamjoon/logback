package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_getProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – helps GC in long test suites.
        factoryBean = null;
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // given – a newly constructed bean (setup in @BeforeEach)
        // when
        String provider = factoryBean.getProvider();
        // then
        assertNull(provider, "Provider should be null by default");
    }

    @Test
    void getProvider_returnsValueAfterSet() {
        // given
        String expectedProvider = "MyProvider";
        factoryBean.setProvider(expectedProvider);
        // when
        String actualProvider = factoryBean.getProvider();
        // then
        assertEquals(expectedProvider, actualProvider, "Provider returned by getProvider() should match the value set via setProvider()");
    }

    /**
     * Group: testGetProviderSetNull
     * After explicitly setting {@code null}, {@code getProvider()} must return {@code null}.
     */
    @Test
    void getProvider_returnsNullAfterSetNull() {
        // given
        factoryBean.setProvider(null);
        // when
        String provider = factoryBean.getProvider();
        // then
        assertNull(provider, "Provider should be null after setProvider(null)");
    }

    /**
     * Group: testGetProviderSetEmptyString
     * Setting an empty string should be reflected exactly (i.e., not converted to {@code null}).
     */
    @Test
    void getProvider_returnsEmptyStringAfterSetEmpty() {
        // given
        String empty = "";
        factoryBean.setProvider(empty);
        // when
        String provider = factoryBean.getProvider();
        // then
        assertEquals(empty, provider, "Provider should be an empty string after setProvider(\"\")");
    }

    /**
     * Group: testGetProviderSetWhitespace
     * Whitespace-only strings are valid provider names and must be returned unchanged.
     */
    @Test
    void getProvider_returnsWhitespaceStringAfterSet() {
        // given
        String whitespace = "   ";
        factoryBean.setProvider(whitespace);
        // when
        String provider = factoryBean.getProvider();
        // then
        assertEquals(whitespace, provider, "Provider should preserve whitespace characters after setProvider(\"   \")");
    }

    /**
     * Group: testGetProviderMultipleUpdates
     * After multiple calls to {@code setProvider}, the last value should win.
     */
    @Test
    void getProvider_reflectsMostRecentValueAfterMultipleUpdates() {
        // given
        factoryBean.setProvider("FirstProvider");
        // overwrite
        factoryBean.setProvider("SecondProvider");
        // when
        String provider = factoryBean.getProvider();
        // then
        assertEquals("SecondProvider", provider, "Provider should reflect the most recent value set via setProvider()");
    }
}