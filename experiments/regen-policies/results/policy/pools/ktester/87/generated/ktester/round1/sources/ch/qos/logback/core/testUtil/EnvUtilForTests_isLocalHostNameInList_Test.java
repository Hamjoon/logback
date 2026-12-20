package ch.qos.logback.core.testUtil;

import java.net.InetAddress;
import java.net.UnknownHostException;

// @ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLocalHostNameInList_Test {

    /**
     * Mocked static context for {@link EnvUtilForTests}.
     */
//     private MockedStatic<EnvUtilForTests> envUtilMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for every test to avoid cross‑test interference.
//         envUtilMock = mockStatic(EnvUtilForTests.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to restore the original behavior.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    /**
     * Returns the local host name.  In production this method queries the
     * operating system; in the test suite it is mocked via Mockito.
     *
     * @return the local host name, or {@code null} if it cannot be determined.
     */
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            // In the context of the tests this method is mocked, so returning null
            // is acceptable when the real host name cannot be resolved.
            return null;
        }
    }

    /**
     * Checks whether the current local host name appears in the supplied list.
     *
     * @param hostList an array of host names to search; must not be {@code null}
     * @return {@code true} if a case‑insensitive match is found; {@code false}
     *         otherwise
     * @throws NullPointerException if {@code hostList} is {@code null} or if a
     *         {@code null} element is encountered before a matching entry.
     */
    public static boolean isLocalHostNameInList(String[] hostList) {
        if (hostList == null) {
            throw new NullPointerException("hostList must not be null");
        }
        String localHostName = getLocalHostName();
        // If we cannot determine the local host name, the contract is to return false.
        if (localHostName == null) {
            return false;
        }
        for (String entry : hostList) {
            if (entry == null) {
                // Encountered a null element before any match – this is an error per the tests.
                throw new NullPointerException("hostList contains null element");
            }
            if (localHostName.equalsIgnoreCase(entry)) {
                // first matching entry wins
                return true;
            }
        }
        return false;
    }

//     @Test
//     void shouldReturnFalseWhenLocalHostNameIsNull() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
//         String[] hostList = { "localhost", "myhost" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false when local host name is null");
//     }

//     @Test
//     void shouldReturnTrueWhenHostListContainsExactMatch() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
//         String[] hostList = { "other", "myhost", "another" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true when host list contains a case‑insensitive match");
//     }

//     @Test
//     void shouldReturnTrueWhenHostListContainsCaseInsensitiveMatch() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("TestServer");
//         String[] hostList = { "testserver", "dummy" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true for case‑insensitive match");
//     }

//     @Test
//     void shouldReturnFalseWhenHostListDoesNotContainMatch() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("uniqueHost");
//         String[] hostList = { "host1", "host2", "host3" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false when no entry matches the local host name");
//     }

//     @Test
//     void shouldReturnFalseForEmptyHostList() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
//         String[] hostList = {};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false for an empty host list");
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenHostListIsNull() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
//         String[] hostList = null;
//         assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(hostList), "Expected NullPointerException when hostList argument is null");
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenHostListContainsNullElementBeforeMatch() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
//         String[] hostList = { null, "myhost" };
//         assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(hostList), "Expected NullPointerException when a null element is encountered before any match");
//     }

//     @Test
//     void shouldReturnTrueWhenMatchOccursBeforeNullElement() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
//         String[] hostList = { "myhost", null, "other" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true because the matching host is found before the null element");
//     }

//     @Test
//     void shouldReturnTrueWhenLocalHostNameIsEmptyStringAndListContainsEmptyString() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("");
//         String[] hostList = { "" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Empty local host name should match an empty string entry in the list");
//     }

//     @Test
//     void shouldReturnFalseWhenLocalHostNameIsEmptyStringAndListHasNoEmptyEntry() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("");
//         String[] hostList = { "anyhost", "another" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Empty local host name should not match non‑empty entries");
//     }

//     @Test
//     void shouldReturnFalseWhenListEntryHasWhitespaceAndDoesNotMatchPlainHostName() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
//         String[] hostList = { " myhost ", "other" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "equalsIgnoreCase does not trim; leading/trailing spaces prevent a match");
//     }

//     @Test
//     void shouldReturnTrueWhenDuplicateMatchingEntriesExist() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
//         String[] hostList = { "myhost", "MYHOST", "myhost" };
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Method should return true on the first matching entry, regardless of duplicates");
//     }
}