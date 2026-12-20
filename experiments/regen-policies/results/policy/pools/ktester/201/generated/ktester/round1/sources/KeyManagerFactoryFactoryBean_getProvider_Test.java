package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_getProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @Test
    void getProvider_returnsNullByDefault() {
        // GIVEN – a newly constructed factory bean (handled in @BeforeEach)
        // WHEN
        String provider = factoryBean.getProvider();
        // THEN
        assertNull(provider, "Provider should be null when not explicitly set");
    }

    @Test
    void getProvider_returnsValueAfterSetProvider() {
        // GIVEN
        String expectedProvider = "MyProvider";
        factoryBean.setProvider(expectedProvider);
        // WHEN
        String actualProvider = factoryBean.getProvider();
        // THEN
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the value previously set via setProvider");
    }

    /**
     * Group: Provider set to an empty string
     *
     * <p>If {@code setProvider("")} is invoked, {@code getProvider()} should return an
     * empty string (i.e., {@code ""}) and not {@code null}.
     */
    @Test
    void getProvider_returnsEmptyStringWhenSetEmpty() {
        // GIVEN
        String expectedProvider = "";
        factoryBean.setProvider(expectedProvider);
        // WHEN
        String actualProvider = factoryBean.getProvider();
        // THEN
        assertNotNull(actualProvider, "Provider should not be null when set to an empty string");
        assertEquals(expectedProvider, actualProvider, "Provider getter should return the empty string that was set");
    }

    /**
     * Group: Provider set to null explicitly
     *
     * <p>When {@code setProvider(null)} is called, {@code getProvider()} should return
     * {@code null}, confirming that the setter accepts {@code null} values.
     */
    @Test
    void getProvider_returnsNullWhenSetNullExplicitly() {
        // GIVEN
        factoryBean.setProvider(null);
        // WHEN
        String actualProvider = factoryBean.getProvider();
        // THEN
        assertNull(actualProvider, "Provider should be null after explicitly setting it to null");
    }
}
