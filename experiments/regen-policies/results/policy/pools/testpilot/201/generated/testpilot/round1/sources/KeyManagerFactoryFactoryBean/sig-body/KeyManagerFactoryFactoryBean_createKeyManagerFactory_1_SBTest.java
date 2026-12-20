package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#createKeyManagerFactory()}.
 * The test covers both branches of the implementation:
 * <ul>
 *   <li>when {@code getProvider()} returns {@code null}</li>
 *   <li>when {@code getProvider()} returns a non‑null value</li>
 * </ul>
 */
public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SBTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Mock the static methods of KeyManagerFactory
        try (MockedStatic<KeyManagerFactory> kmfStatic = Mockito.mockStatic(KeyManagerFactory.class)) {

            /* -------------------------------------------------
             *  1) Provider is null – should call getInstance(String)
             * ------------------------------------------------- */
            final String algNoProvider = "TestAlg";
            KeyManagerFactory mockFactoryNoProvider = Mockito.mock(KeyManagerFactory.class);
            kmfStatic.when(() -> KeyManagerFactory.getInstance(algNoProvider))
                     .thenReturn(mockFactoryNoProvider);

            // Create a bean that returns the algorithm and a null provider
            KeyManagerFactoryFactoryBean beanNoProvider = new KeyManagerFactoryFactoryBean() {
                @Override
                public String getAlgorithm() {
                    return algNoProvider;
                }

                @Override
                public String getProvider() {
                    return null;
                }
            };

            // Invoke the method under test
            KeyManagerFactory resultNoProvider = beanNoProvider.createKeyManagerFactory();

            // Verify the returned instance is the mocked one
            assertSame("Factory should be the mock returned for null provider", mockFactoryNoProvider, resultNoProvider);
            // Verify the static call was performed exactly once with the expected argument
            kmfStatic.verify(() -> KeyManagerFactory.getInstance(algNoProvider));
            kmfStatic.verifyNoMoreInteractions();

            /* -------------------------------------------------
             *  2) Provider is non‑null – should call getInstance(String, String)
             * ------------------------------------------------- */
            final String algWithProvider = "OtherAlg";
            final String provider = "TestProvider";
            KeyManagerFactory mockFactoryWithProvider = Mockito.mock(KeyManagerFactory.class);
            kmfStatic.when(() -> KeyManagerFactory.getInstance(algWithProvider, provider))
                     .thenReturn(mockFactoryWithProvider);

            // Create a bean that returns the algorithm and a concrete provider
            KeyManagerFactoryFactoryBean beanWithProvider = new KeyManagerFactoryFactoryBean() {
                @Override
                public String getAlgorithm() {
                    return algWithProvider;
                }

                @Override
                public String getProvider() {
                    return provider;
                }
            };

            // Invoke the method under test
            KeyManagerFactory resultWithProvider = beanWithProvider.createKeyManagerFactory();

            // Verify the returned instance is the mocked one
            assertSame("Factory should be the mock returned for non‑null provider", mockFactoryWithProvider, resultWithProvider);
            // Verify the static call was performed exactly once with the expected arguments
            kmfStatic.verify(() -> KeyManagerFactory.getInstance(algWithProvider, provider));
        }
    }
}
