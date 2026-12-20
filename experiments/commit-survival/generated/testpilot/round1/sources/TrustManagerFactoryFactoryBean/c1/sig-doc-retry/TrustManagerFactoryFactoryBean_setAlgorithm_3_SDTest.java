package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 *
 * The original test used Spring‑specific lifecycle methods that are not present
 * in Logback's {@code TrustManagerFactoryFactoryBean}.  This version adapts the
 * test to the actual Logback API:
 *
 * <ul>
 *   <li>Initialisation is performed via the {@code LifeCycle} interface
 *       (method {@code start()}) if the bean implements it.</li>
 *   <li>The created {@link TrustManagerFactory} is obtained via reflection
 *       from the {@code getObject()} method, which is defined by Logback's
 *       {@code FactoryBean} contract but is not part of the public API of the
 *       concrete class.</li>
 * </ul>
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and choose a known algorithm.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = "PKIX";

        // Act: set the algorithm and initialise the bean.
        bean.setAlgorithm(expectedAlgorithm);

        // The bean implements Logback's LifeCycle interface; start it if possible.
        try {
            Method startMethod = bean.getClass().getMethod("start");
            startMethod.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // If the bean does not have a start() method, we simply proceed –
            // the algorithm will be applied when the object is requested.
        }

        // Retrieve the created TrustManagerFactory via the FactoryBean contract.
        Method getObjectMethod = bean.getClass().getMethod("getObject");
        Object tmfObject = getObjectMethod.invoke(bean);
        assertNotNull("FactoryBean should have produced a TrustManagerFactory", tmfObject);
        assertTrue("Returned object must be a TrustManagerFactory",
                tmfObject instanceof TrustManagerFactory);
        TrustManagerFactory tmf = (TrustManagerFactory) tmfObject;

        // Assert: the produced TrustManagerFactory must use the algorithm we set.
        assertEquals("Algorithm set via setAlgorithm should be reflected in the created TrustManagerFactory",
                expectedAlgorithm, tmf.getAlgorithm());
    }
}
