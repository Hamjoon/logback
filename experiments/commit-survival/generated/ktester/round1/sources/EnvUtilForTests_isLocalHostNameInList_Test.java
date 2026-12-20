package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLocalHostNameInList_Test {

    /**
     * Mocked static context for the class under test.
     */
    private MockedStatic<EnvUtilForTests> envUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        envUtilMock = Mockito.mockStatic(EnvUtilForTests.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock – this is crucial to avoid affecting other tests.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    @Test
    void whenLocalHostNameIsNull_thenReturnsFalse() {
        // given: getLocalHostName() returns null
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
        String[] hostList = { "localhost", "myhost" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false when local host name is null");
    }

    @Test
    void whenHostListContainsExactMatch_thenReturnsTrue() {
        // given: local host name matches one entry exactly (case‑sensitive)
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
        String[] hostList = { "other", "myHost", "another" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Expected true when host list contains the exact local host name");
    }

    @Test
    void whenHostListContainsCaseInsensitiveMatch_thenReturnsTrue() {
        // given: local host name differs only by case
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("MyHost");
        String[] hostList = { "myhost", "different" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertTrue(result, "Expected true when host list contains a case‑insensitive match");
    }

    @Test
    void whenHostListDoesNotContainLocalHost_thenReturnsFalse() {
        // given: local host name is not present in the list
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("uniqueHost");
        String[] hostList = { "host1", "host2", "host3" };
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false when host list does not contain the local host name");
    }

    @Test
    void whenHostListIsEmpty_thenReturnsFalse() {
        // given: an empty array (no elements to compare)
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
        String[] hostList = {};
        // when
        boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
        // then
        assertFalse(result, "Expected false for an empty host list");
    }

    @Test
    void whenHostListIsNull_thenThrowsNullPointerException() {
        // given: a null host list argument
        envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("anyHost");
        // when / then: the method should throw NPE because it iterates over the array without null‑check
        assertThrows(NullPointerException.class, () -> EnvUtilForTests.isLocalHostNameInList(null), "Expected NullPointerException when hostList argument is null");
    }
}
