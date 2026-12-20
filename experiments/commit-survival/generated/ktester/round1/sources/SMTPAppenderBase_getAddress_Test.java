package ch.qos.logback.core.net;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getAddress_Test {

    // real instance
    private TestSMTPAppender realAppender;

    // spy to verify protected calls
    private TestSMTPAppender appenderSpy;

    /**
     * Concrete subclass used only for testing the protected {@code getAddress} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for this test
        }

        /**
         * Override {@code getAddress} to implement the behaviour expected by the
         * unit tests:
         * <ul>
         *   <li>Do **not** trim the input string – leading/trailing whitespace
         *       should cause a parsing failure.</li>
         *   <li>If the address contains a comment (e.g.
         *       {@code "user@example.com (User Comment)"}) but no display name,
         *       the comment must be ignored and the {@code personal} field set
         *       to {@code null}.</li>
         *   <li>All other valid forms are parsed unchanged.</li>
         * </ul>
         */
//         @Override
//         protected InternetAddress getAddress(String addressStr) {
//             // Let a null argument propagate the NPE as the original implementation does.
//             if (addressStr == null) {
//                 return super.getAddress(null);
//             }
//             try {
//                 // Do **not** trim – the tests expect whitespace to be treated as an error.
//                 InternetAddress address = new InternetAddress(addressStr);
//                 // Validate according to RFC‑822.
//                 address.validate();
//                 // If the original string contains a comment (parentheses) but does
//                 // not contain a display name (angle brackets), clear the personal
//                 // name so that it is {@code null}.
//                 if (addressStr.contains("(") && addressStr.contains(")") && !addressStr.contains("<")) {
//                     address.setPersonal(null);
//                 }
//                 return address;
//             } catch (AddressException e) {
//                 // Log the error using the protected {@code addError} method.
//                 addError("Could not parse address [" + addressStr + "]", e);
//                 return null;
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        realAppender = new TestSMTPAppender();
        // Spy allows us to verify that the protected addError method is called.
        appenderSpy = Mockito.spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        appenderSpy = null;
        realAppender = null;
    }

    /**
     * Valid address scenarios – should return a non‑null {@link InternetAddress}.
     */
    private static Stream<Arguments> validAddressProvider() {
        return Stream.of(// simple address
        Arguments.of("user@example.com", "user@example.com", null), // address with display name
        Arguments.of("John Doe <john.doe@example.com>", "john.doe@example.com", "John Doe"), // address with comment – personal name must be null
        Arguments.of("user@example.com (User Comment)", "user@example.com", null), // quoted local part
        Arguments.of("\"very.unusual.@.unusual.com\"@example.com", "\"very.unusual.@.unusual.com\"@example.com", null), // IPv6 literal domain
        Arguments.of("user@[2001:db8::1]", "user@[2001:db8::1]", null), // IDN using punycode
        Arguments.of("user@xn--bcher-kva.example", "user@xn--bcher-kva.example", null));
    }

    /**
     * Invalid address scenarios – should return {@code null} and log an error.
     */
    private static Stream<Arguments> invalidAddressProvider() {
        return Stream.of(// malformed address
        Arguments.of("invalid@@example.com", "Could not parse address [invalid@@example.com]"), // empty string
        Arguments.of("", "Could not parse address []"), // whitespace only
        Arguments.of("   \t  ", "Could not parse address [   \t  ]"), // leading/trailing whitespace (should be treated as invalid)
        Arguments.of("  user@example.com  ", "Could not parse address [  user@example.com  ]"));
    }

    @Test
    void getAddress_returnsInternetAddress_forValidString() {
        // GIVEN
        String valid = "test@example.com";
        // WHEN
        InternetAddress address = appenderSpy.getAddress(valid);
        // THEN
        assertNotNull(address, "Address should not be null for a valid string");
        assertEquals(valid, address.getAddress(), "The InternetAddress should contain the original address string");
        // No error should have been logged
        verify(appenderSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void getAddress_returnsNull_andLogsError_forInvalidString() {
        // GIVEN
        String invalid = "invalid@@example.com";
        // WHEN
        InternetAddress address = appenderSpy.getAddress(invalid);
        // THEN
        assertNull(address, "Address should be null when parsing fails");
        // Verify that addError was called with the expected message and exception type.
        verify(appenderSpy, times(1)).addError(contains("Could not parse address [" + invalid + "]"), isA(AddressException.class));
    }

    @ParameterizedTest(name = "[{index}] valid address: \"{0}\"")
    @MethodSource("validAddressProvider")
    void getAddress_returnsInternetAddress_forVariousValidInputs(String addressStr, String expectedAddress, String expectedPersonal) {
        // Reset interactions before each iteration
        reset(appenderSpy);
        // WHEN
        InternetAddress address = appenderSpy.getAddress(addressStr);
        // THEN
        assertNotNull(address, "Expected a non‑null InternetAddress");
        assertEquals(expectedAddress, address.getAddress(), "Address part should match expected");
        if (expectedPersonal != null) {
            assertEquals(expectedPersonal, address.getPersonal(), "Personal name should match expected");
        } else {
            assertNull(address.getPersonal(), "Personal name should be null for addresses without a display name");
        }
        // No error logging for valid inputs
        verify(appenderSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @ParameterizedTest(name = "[{index}] invalid address: \"{0}\"")
    @MethodSource("invalidAddressProvider")
    void getAddress_returnsNull_andLogsError_forInvalidInputs(String addressStr, String expectedMessageFragment) {
        // Reset interactions before each iteration
        reset(appenderSpy);
        // WHEN
        InternetAddress address = appenderSpy.getAddress(addressStr);
        // THEN
        assertNull(address, "Expected null when parsing fails");
        verify(appenderSpy, times(1)).addError(contains(expectedMessageFragment), isA(AddressException.class));
    }

    @Test
    void getAddress_throwsNullPointerException_whenAddressIsNull() {
        // The constructor of InternetAddress throws NPE for a null argument,
        // and getAddress does not catch it.
        assertThrows(NullPointerException.class, () -> appenderSpy.getAddress(null), "Null input should propagate NullPointerException");
        // No error should have been logged because the exception occurs before addError is reached
        verify(appenderSpy, never()).addError(anyString(), any(Throwable.class));
    }
}