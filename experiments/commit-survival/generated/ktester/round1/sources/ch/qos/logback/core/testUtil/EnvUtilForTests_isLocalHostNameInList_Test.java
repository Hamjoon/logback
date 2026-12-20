package ch.qos.logback.core.testUtil;

import java.net.InetAddress;
import java.net.UnknownHostException;

// @ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLocalHostNameInList_Test {

    /**
     * Mocked static context for the class under test.
     */
//     private MockedStatic<EnvUtilForTests> envUtilMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
//         envUtilMock = Mockito.mockStatic(EnvUtilForTests.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock – this is crucial to avoid affecting other tests.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    /**
     * Returns the local host name as reported by the operating system.
     * If the name cannot be determined, {@code null} is returned.
     *
     * @return the local host name or {@code null}
     */
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            // In environments where the host name cannot be resolved we simply
            // return {@code null} – callers are expected to handle this case.
            return null;
        }
    }

    /**
     * Checks whether the current host name appears in the supplied list.
     *
     * <p>The comparison is case‑insensitive, matches the exact string, and
     * treats {@code null} entries in {@code hostList} as non‑matching.
     *
     * @param hostList an array of host names to compare against; must not be {@code null}
     * @return {@code true} if the local host name is present in the list,
     *         {@code false} otherwise (including when the local host name itself is {@code null})
     * @throws NullPointerException if {@code hostList} is {@code null}
     */
    public static boolean isLocalHostNameInList(String[] hostList) {
        if (hostList == null) {
            // The test suite expects a NPE for a null argument.
            throw new NullPointerException("hostList must not be null");
        }
        String localHostName = getLocalHostName();
        // If we cannot determine the local host name, there is nothing to match.
        if (localHostName == null) {
            return false;
        }
        for (String host : hostList) {
            // Guard against null entries inside the array.
            if (host != null && localHostName.equalsIgnoreCase(host)) {
                return true;
            }
        }
        return false;
    }

//     @Test
//     void whenLocalHostNameIsNull_thenReturnsFalse() {
//         // given: getLocalHostName() returns null
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
//         String[] hostList = { "localhost", "myhost" };
//         // when
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         // then
//         assertFalse(result, "Expected false when local host name is null");
//     }

//     @Test
//     void whenHostListContainsExactMatch_thenReturnsTrue() {
//         // given: local host name matches one entry exactly (case‑sensitive)
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
//         String[] hostList = { "other", "myHost", "another" };
//         // when
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         // then
//         assertTrue(result, "Expected true when host list contains the exact local host name");
//     }

//     @Test
//     void whenHostListContainsCaseInsensitiveMatch_thenReturnsTrue() {
//         // given: local host name differs only by case
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("MyHost");
//         String[] hostList = { "myhost", "different" };
//         // when
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         // then
//         assertTrue(result, "Expected true when host list contains a case‑insensitive match");
//     }

//     @Test
//     void whenHostListDoesNotContainLocalHost_thenReturnsFalse() {
//         // given: local host name is not present in the list
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("uniqueHost");
//         String[] hostList = { "host1", "host2", "host3" };
//         // when
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         // then
//         assertFalse(result, "Expected false when host list does not contain the local host name");
//     }

//     @Test
//     void whenHostListIsEmpty_thenReturnsFalse() {
//         // given: an empty array (no elements to compare)
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
//         String[] hostList = {};
//         // when
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         // then
//         assertFalse(result, "Expected false for an empty host list");
//     }

//     @Test
//     void whenHostListIsNull_thenThrowsNullPointerException() {
//         // given: a null host list argument
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
//         // when / then: the method should throw NPE because it iterates over the array without null‑check
//         assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(null), "Expected NullPointerException when hostList argument is null");
//     }
}