package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NetworkAddressUtil}.
 *
 * The tests cover:
 *   • normal execution of the public static methods {@code getLocalHostName()} and {@code getCanonicalLocalHostName()};
 *   • the fallback logic when {@code InetAddress.getLocalHost()} throws {@link UnknownHostException};
 *   • the private helper {@code acceptableAddress(InetAddress)} (via reflection);
 *   • the private fallback {@code getLocalAddressAsString()} (via static mocking of {@link NetworkInterface});
 *   • the instance methods {@code safelyGetLocalHostName()} and {@code safelyGetCanonicalLocalHostName()}
 *     both for the success path and for the error path (using static mocking to force exceptions).
 *
 * No library classes are mocked – only JDK classes are static‑mocked with Mockito‑inline,
 * which is permitted by the problem statement.
 */
public class NetworkAddressUtilTest {

    /** Minimal {@link Context} implementation needed for the constructor of {@link NetworkAddressUtil}. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private NetworkAddressUtil util;

    @Before
    public void setUp() {
        util = new NetworkAddressUtil(new SimpleContext());
    }

    @After
    public void tearDown() {
        util = null;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the public static methods                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetLocalHostName_success() throws Exception {
        String result = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Hostname must not be null", result);
        assertThat(result, not(isEmptyOrNullString()));
    }

    @Test
    public void testGetLocalHostName_fallbackUsesAcceptableAddress() throws Exception {
        // Force InetAddress.getLocalHost() to throw UnknownHostException
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());

            // Mock a single network interface that returns one acceptable address (e.g. 1.2.3.4)
            InetAddress acceptable = InetAddress.getByName("1.2.3.4");
            NetworkInterface mockedInterface = Mockito.mock(NetworkInterface.class);
            Enumeration<InetAddress> addrEnum = Collections.enumeration(Collections.singletonList(acceptable));
            Mockito.when(mockedInterface.getInetAddresses()).thenReturn(addrEnum);

            Enumeration<NetworkInterface> ifaceEnum = Collections.enumeration(Collections.singletonList(mockedInterface));
            try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
                netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(ifaceEnum);

                String result = NetworkAddressUtil.getLocalHostName();
                assertEquals("Fallback must return the acceptable address string", "1.2.3.4", result);
            }
        }
    }

    @Test
    public void testGetCanonicalLocalHostName_success() throws Exception {
        String result = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical hostname must not be null", result);
        assertThat(result, not(isEmptyOrNullString()));
    }

    @Test
    public void testGetCanonicalLocalHostName_fallbackUsesAcceptableAddress() throws Exception {
        // Force InetAddress.getLocalHost() to throw UnknownHostException
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());

            // Prepare a non‑loopback IPv6 address that is acceptable
            InetAddress acceptable = InetAddress.getByName("2001:db8::1");
            NetworkInterface mockedInterface = Mockito.mock(NetworkInterface.class);
            Enumeration<InetAddress> addrEnum = Collections.enumeration(Collections.singletonList(acceptable));
            Mockito.when(mockedInterface.getInetAddresses()).thenReturn(addrEnum);

            Enumeration<NetworkInterface> ifaceEnum = Collections.enumeration(Collections.singletonList(mockedInterface));
            try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
                netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(ifaceEnum);

                String result = NetworkAddressUtil.getCanonicalLocalHostName();
                assertEquals("Fallback must return the acceptable address string", "2001:db8::1", result);
            }
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the private helper methods (via reflection)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAcceptableAddress_variousScenarios() throws Exception {
        // Use reflection to obtain the private static method
        java.lang.reflect.Method method = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        method.setAccessible(true);

        // Loopback address – should be rejected
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse((Boolean) method.invoke(null, loopback));

        // Any‑local address (0.0.0.0) – should be rejected
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse((Boolean) method.invoke(null, anyLocal));

        // Link‑local address (169.254.1.1) – should be rejected
        InetAddress linkLocal = InetAddress.getByName("169.254.1.1");
        assertFalse((Boolean) method.invoke(null, linkLocal));

        // Normal IPv4 address – should be accepted
        InetAddress normal = InetAddress.getByName("8.8.8.8");
        assertTrue((Boolean) method.invoke(null, normal));

        // Null – should be rejected
        assertFalse((Boolean) method.invoke(null, new Object[]{null}));
    }

    @Test
    public void testGetLocalAddressAsString_successfulPath() throws Exception {
        // Mock two interfaces: the first returns only loopback addresses,
        // the second returns an acceptable address.
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        InetAddress acceptable = InetAddress.getByName("10.20.30.40");

        NetworkInterface iface1 = Mockito.mock(NetworkInterface.class);
        NetworkInterface iface2 = Mockito.mock(NetworkInterface.class);

        Mockito.when(iface1.getInetAddresses())
                .thenReturn(Collections.enumeration(Collections.singletonList(loopback)));
        Mockito.when(iface2.getInetAddresses())
                .thenReturn(Collections.enumeration(Collections.singletonList(acceptable)));

        Enumeration<NetworkInterface> ifaceEnum = Collections.enumeration(Arrays.asList(iface1, iface2));

        try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
            netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(ifaceEnum);

            // Use reflection to invoke the private static method
            java.lang.reflect.Method method = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
            method.setAccessible(true);
            String result = (String) method.invoke(null);
            assertEquals("Should return the first acceptable address encountered", "10.20.30.40", result);
        }
    }

    @Test(expected = UnknownHostException.class)
    public void testGetLocalAddressAsString_noAcceptableAddress() throws Exception {
        // All interfaces return only loopback addresses → method must throw UnknownHostException
        InetAddress loopback1 = InetAddress.getByName("127.0.0.1");
        InetAddress loopback2 = InetAddress.getByName("::1");

        NetworkInterface iface1 = Mockito.mock(NetworkInterface.class);
        NetworkInterface iface2 = Mockito.mock(NetworkInterface.class);
        Mockito.when(iface1.getInetAddresses())
                .thenReturn(Collections.enumeration(Collections.singletonList(loopback1)));
        Mockito.when(iface2.getInetAddresses())
                .thenReturn(Collections.enumeration(Collections.singletonList(loopback2)));

        Enumeration<NetworkInterface> ifaceEnum = Collections.enumeration(Arrays.asList(iface1, iface2));

        try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
            netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(ifaceEnum);

            // Invoke the private method
            java.lang.reflect.Method method = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
            method.setAccessible(true);
            method.invoke(null); // should throw InvocationTargetException wrapping UnknownHostException
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Unwrap the cause so JUnit sees the expected exception type
            throw (UnknownHostException) e.getCause();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the instance “safely” methods                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSafelyGetLocalHostName_success() throws Exception {
        String result = util.safelyGetLocalHostName();
        assertNotNull(result);
        assertThat(result, not(isEmptyOrNullString()));
    }

    @Test
    public void testSafelyGetLocalHostName_errorPath() throws Exception {
        // Force getLocalHostName() to throw UnknownHostException via static mocking
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());

            // Mock NetworkInterface to have no acceptable address → getLocalAddressAsString will throw
            try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
                netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(Collections.emptyEnumeration());

                String result = util.safelyGetLocalHostName();
                assertEquals("When an exception occurs the fallback constant must be returned",
                        CoreConstants.UNKNOWN_LOCALHOST, result);
            }
        }
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_success() throws Exception {
        String result = util.safelyGetCanonicalLocalHostName();
        assertNotNull(result);
        assertThat(result, not(isEmptyOrNullString()));
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_errorPath() throws Exception {
        // Force getCanonicalLocalHostName() to throw UnknownHostException
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());

            // No acceptable network interfaces → fallback throws → method returns UNKNOWN_LOCALHOST
            try (MockedStatic<NetworkInterface> netMock = Mockito.mockStatic(NetworkInterface.class)) {
                netMock.when(NetworkInterface::getNetworkInterfaces).thenReturn(Collections.emptyEnumeration());

                String result = util.safelyGetCanonicalLocalHostName();
                assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            }
        }
    }
}
