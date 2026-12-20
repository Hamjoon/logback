package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.AccessControlException;

@ExtendWith(MockitoExtension.class)
class CanonicalHostNamePropertyDefiner_getPropertyValue_Test {

    @Mock
    Context // mock for the Logback Context
    mockContext;

    // Holds the mock construction of NetworkAddressUtil so we can close it after each test
    private MockedConstruction<NetworkAddressUtil> networkUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the constructor of NetworkAddressUtil so that any new instance created inside
        // CanonicalHostNamePropertyDefiner.getPropertyValue() returns a mock whose
        // safelyGetCanonicalLocalHostName() method yields a predictable value.
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, context) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("mocked-canonical-host"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the mock construction to avoid interference with other tests
        if (networkUtilMock != null) {
            networkUtilMock.close();
        }
    }

    @Test
    void shouldReturnCanonicalHostNameFromNetworkAddressUtil() {
        // given
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // PropertyDefinerBase provides setContext()
        definer.setContext(mockContext);
        // when
        String result = definer.getPropertyValue();
        // then
        assertEquals("mocked-canonical-host", result, "The property value should be delegated to NetworkAddressUtil.safelyGetCanonicalLocalHostName()");
    }

    /**
     * Normal hostname retrieval – the mocked util returns a valid host name.
     */
    @Test
    void normalHostnameRetrieval() {
        // arrange – override the default mock to return the expected value
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-host.example.com"));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        // act
        String result = definer.getPropertyValue();
        // assert
        assertEquals("my-host.example.com", result, "When the underlying NetworkAddressUtil returns a valid canonical host name, " + "getPropertyValue should return that exact string.");
    }

    /**
     * When the util returns {@code null}, the method should propagate the null.
     */
    @Test
    void nullHostnameHandling() {
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        assertNull(definer.getPropertyValue(), "Null returned by safelyGetCanonicalLocalHostName() must be propagated unchanged.");
    }

    /**
     * RuntimeException thrown by the util must be propagated.
     */
    @Test
    void exceptionPropagationRuntimeException() {
        RuntimeException simulated = new RuntimeException("simulated failure");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        RuntimeException thrown = assertThrows(RuntimeException.class, definer::getPropertyValue, "RuntimeException should not be caught by getPropertyValue()");
        assertSame(simulated, thrown);
    }

    /**
     * Empty string should be returned unchanged.
     */
    @Test
    void emptyHostnameHandling() {
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(""));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        assertEquals("", definer.getPropertyValue(), "Empty string must be returned unchanged.");
    }

    /**
     * Whitespace‑only string should be returned unchanged.
     */
    @Test
    void whitespaceHostnameHandling() {
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("   "));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        assertEquals("   ", definer.getPropertyValue(), "Whitespace‑only hostname must be returned unchanged.");
    }

    /**
     * Unicode and special characters must be preserved.
     */
    @Test
    void specialCharactersHostname() {
        String special = "host_ß-测试.例子";
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(special));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        assertEquals(special, definer.getPropertyValue(), "Hostname containing Unicode and special characters must be returned unchanged.");
    }

    /**
     * Multiple invocations should yield the same value each time (no caching).
     */
    @Test
    void multipleInvocationsConsistency() {
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("consistent-host.example.com"));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        String third = definer.getPropertyValue();
        assertEquals("consistent-host.example.com", first);
        assertEquals(first, second, "Second call should return the same value as the first.");
        assertEquals(first, third, "Third call should also return the same value.");
    }

    /**
     * A null context must not prevent NetworkAddressUtil instantiation.
     */
    @Test
    void nullContextHandling() {
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("fallback-host.local"));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // deliberately do NOT set a context – PropertyDefinerBase defaults to null
        assertEquals("fallback-host.local", definer.getPropertyValue(), "Even with a null context, getPropertyValue should delegate to NetworkAddressUtil.");
    }

    /**
     * IllegalStateException must be propagated unchanged.
     */
    @Test
    void illegalStateExceptionPropagation() {
        IllegalStateException simulated = new IllegalStateException("simulated illegal state");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, definer::getPropertyValue);
        assertSame(simulated, thrown);
    }

    /**
     * AccessControlException must be propagated unchanged.
     */
    @Test
    void accessControlExceptionPropagation() {
        AccessControlException simulated = new AccessControlException("simulated security violation");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        AccessControlException thrown = assertThrows(AccessControlException.class, definer::getPropertyValue);
        assertSame(simulated, thrown);
    }

    /**
     * NullPointerException must be propagated unchanged.
     */
    @Test
    void nullPointerExceptionPropagation() {
        NullPointerException simulated = new NullPointerException("simulated NPE in safelyGetCanonicalLocalHostName");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        NullPointerException thrown = assertThrows(NullPointerException.class, definer::getPropertyValue);
        assertSame(simulated, thrown);
    }

    /**
     * IllegalArgumentException must be propagated unchanged.
     */
    @Test
    void illegalArgumentExceptionPropagation() {
        IllegalArgumentException simulated = new IllegalArgumentException("simulated illegal argument");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, definer::getPropertyValue);
        assertSame(simulated, thrown);
    }

    /**
     * SecurityException must be propagated unchanged.
     */
    @Test
    void securityExceptionPropagation() {
        SecurityException simulated = new SecurityException("simulated security violation");
        networkUtilMock.close();
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(simulated));
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        SecurityException thrown = assertThrows(SecurityException.class, definer::getPropertyValue);
        assertSame(simulated, thrown);
    }

    /**
     * Constructor failure of NetworkAddressUtil must be propagated.
     */
    @Test
    void constructorExceptionPropagation() {
        // Close the default mock construction first
        networkUtilMock.close();
        // Mock the constructor to throw an IllegalArgumentException during instantiation
        networkUtilMock = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // Simulate a failure in the constructor by throwing from the initializer
            throw new IllegalArgumentException("simulated constructor failure");
        });
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, definer::getPropertyValue);
        assertEquals("simulated constructor failure", thrown.getMessage(), "Constructor exception should propagate unchanged.");
    }
}
