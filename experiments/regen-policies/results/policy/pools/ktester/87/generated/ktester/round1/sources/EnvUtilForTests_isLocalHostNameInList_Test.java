package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLocalHostNameInList_Test {

    /**
     * Mocked static context for {@link EnvUtilForTests}.
     */
    private MockedStatic<EnvUtilForTests> envUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for every test to avoid cross‑test interference.
        envUtilMock = mockStatic(EnvUtilForTests.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to restore the original behavior.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    @Test
    void shouldReturnFalseWhenLocalHostNameIsNull() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
        String[] hostList = { "localhost", "myhost" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false when local host name is null");
    }

    @Test
    void shouldReturnTrueWhenHostListContainsExactMatch() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
        String[] hostList = { "other", "myhost", "another" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Expected true when host list contains a case‑insensitive match");
    }

    @Test
    void shouldReturnTrueWhenHostListContainsCaseInsensitiveMatch() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("TestServer");
        String[] hostList = { "testserver", "dummy" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Expected true for case‑insensitive match");
    }

    @Test
    void shouldReturnFalseWhenHostListDoesNotContainMatch() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("uniqueHost");
        String[] hostList = { "host1", "host2", "host3" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false when no entry matches the local host name");
    }

    @Test
    void shouldReturnFalseForEmptyHostList() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
        String[] hostList = {};
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false for an empty host list");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenHostListIsNull() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
        String[] hostList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(hostList), "Expected NullPointerException when hostList argument is null");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenHostListContainsNullElementBeforeMatch() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
        String[] hostList = { null, "myhost" };
        // when / then
        assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(hostList), "Expected NullPointerException when a null element is encountered before any match");
    }

    @Test
    void shouldReturnTrueWhenMatchOccursBeforeNullElement() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
        String[] hostList = { "myhost", null, "other" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Expected true because the matching host is found before the null element");
    }

    @Test
    void shouldReturnTrueWhenLocalHostNameIsEmptyStringAndListContainsEmptyString() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("");
        String[] hostList = { "" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Empty local host name should match an empty string entry in the list");
    }

    @Test
    void shouldReturnFalseWhenLocalHostNameIsEmptyStringAndListHasNoEmptyEntry() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("");
        String[] hostList = { "anyhost", "another" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Empty local host name should not match non‑empty entries");
    }

    @Test
    void shouldReturnFalseWhenListEntryHasWhitespaceAndDoesNotMatchPlainHostName() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
        String[] hostList = { " myhost ", "other" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "equalsIgnoreCase does not trim; leading/trailing spaces prevent a match");
    }

    @Test
    void shouldReturnTrueWhenDuplicateMatchingEntriesExist() {
        // given
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
        String[] hostList = { "myhost", "MYHOST", "myhost" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Method should return true on the first matching entry, regardless of duplicates");
    }
}
