package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

/**
 * Unit tests for {@link EnvUtilForTests#isLocalHostNameInList(String[])}.
 * The static method {@link EnvUtilForTests#getLocalHostName()} is mocked
 * using Mockito's {@link MockedStatic} facility.
 */
@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLocalHostNameInList_Test {

    /**
     * Mocked static scope for {@link EnvUtilForTests}.
     */
    private MockedStatic<EnvUtilForTests> envUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test contamination.
        envUtilMock = Mockito.mockStatic(EnvUtilForTests.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    // -----------------------------------------------------------------
    // Parameter providers
    // -----------------------------------------------------------------
    static Stream<Arguments> matchingNameProvider() {
        return Stream.of(
                arguments((Object) new String[]{"LOCALHOST", "example.com"}),
                arguments((Object) new String[]{"example.com", "LOCALHOST"})
        );
    }

    static Stream<Arguments> emptyLocalHostProvider() {
        return Stream.of(
                arguments(new String[]{""}, true),
                arguments(new String[]{"localhost"}, false)
        );
    }

    static Stream<Arguments> whitespaceLocalHostProvider() {
        return Stream.of(
                arguments(new String[]{"   "}, true),
                arguments(new String[]{" ", "localhost"}, false)
        );
    }

    // -----------------------------------------------------------------
    // Simple test cases
    // -----------------------------------------------------------------
//     @Test
//     void whenLocalHostNameIsNull_thenReturnsFalse() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
//         String[] hostList = {"anyHost", "another"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false when local host name is null");
//     }

//     @Test
//     void whenHostListContainsMatchingNameIgnoringCase_thenReturnsTrue() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("MyHost");
//         String[] hostList = {"otherHost", "myhost", "different"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true when host list contains the local host name (case‑insensitive)");
//     }

//     @Test
//     void whenHostListDoesNotContainLocalHostName_thenReturnsFalse() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("UniqueHost");
//         String[] hostList = {"hostA", "hostB", "hostC"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false when host list does not contain the local host name");
//     }

//     @Test
//     void whenHostListIsEmpty_thenReturnsFalse() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("someHost");
//         String[] emptyList = {};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(emptyList);
//         assertFalse(result, "Expected false for an empty host list");
//     }

//     @Test
//     void whenHostListContainsNullElements_thenIgnoresThemAndReturnsCorrectResult() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("validHost");
//         String[] hostList = {null, "VALIDHOST", null};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true when a non‑null element matches the local host name");
//     }

    // -----------------------------------------------------------------
    // Parameterized tests
    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] hostList={0}")
//     @MethodSource("matchingNameProvider")
//     void whenHostListContainsMatchingNameIgnoringCase_parameterized(String[] hostList) {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true when host list contains a case‑insensitive match");
//     }

//     @Test
//     void whenHostListDoesNotContainLocalHostName_caseInsensitive() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"example.com", "myhost"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false when no entry matches the local host name");
//     }

//     @Test
//     void whenHostListIsNull_thenThrowsNullPointerException() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("any");
//         assertThrows(NullPointerException.class,
//                 () -> EnvUtilForTests.isLocalHostNameInList(null),
//                 "Expected NPE when host list argument is null");
//     }

//     @Test
//     void whenHostListContainsNullElement_withoutEarlyMatch_thenThrowsNullPointerException() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("somehost");
//         String[] hostList = {null, "localhost"};
//         assertThrows(NullPointerException.class,
//                 () -> EnvUtilForTests.isLocalHostNameInList(hostList),
//                 "Expected NPE when iterating over a null element");
//     }

//     @Test
//     void whenSingleElementMatchesLocalHostName_thenReturnsTrue() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"localhost"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true for a single‑element matching list");
//     }

//     @Test
//     void whenSingleElementDoesNotMatchLocalHostName_thenReturnsFalse() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"example.com"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Expected false for a single‑element non‑matching list");
//     }

//     @Test
//     void whenDuplicateMatchingEntriesExist_thenReturnsTrue() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"localhost", "localhost"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true when duplicates of the matching host are present");
//     }

//     @Test
//     void whenMatchOccursBeforeNullElement_thenReturnsTrueWithoutException() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"localhost", null, "example.com"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertTrue(result, "Expected true and no NPE because match occurs before the null entry");
//     }

//     @ParameterizedTest(name = "[{index}] hostList={0}")
//     @MethodSource("emptyLocalHostProvider")
//     void whenLocalHostNameIsEmptyString(String[] hostList, boolean expected) {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("");
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertEquals(expected, result, "Unexpected result when local host name is empty string");
//     }

//     @ParameterizedTest(name = "[{index}] hostList={0}")
//     @MethodSource("whitespaceLocalHostProvider")
//     void whenLocalHostNameIsWhitespaceOnly(String[] hostList, boolean expected) {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("   ");
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertEquals(expected, result, "Unexpected result when local host name consists solely of whitespace");
//     }

//     @Test
//     void whenHostListEntryHasSurroundingSpaces_thenDoesNotMatch() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {" localhost "};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "equalsIgnoreCase does not trim; surrounding spaces should cause mismatch");
//     }

//     @Test
//     void whenHostListContainsEmptyStringAndLocalHostIsNonEmpty_thenReturnsFalse() {
//         envUtilMock.when(EnvUtilForTests::getLocalHostName).thenReturn("localhost");
//         String[] hostList = {"", "example.com"};
//         boolean result = EnvUtilForTests.isLocalHostNameInList(hostList);
//         assertFalse(result, "Empty string in list must not match a non‑empty local host name");
//     }
}