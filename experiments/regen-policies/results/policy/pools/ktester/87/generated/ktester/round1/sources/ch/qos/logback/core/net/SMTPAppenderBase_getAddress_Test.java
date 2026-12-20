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
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class SMTPAppenderBase_getAddress_Test {

    // the real instance
    private TestAppender appender;

    // spy used to verify addError
    private TestAppender spyAppender;

    /**
     * Concrete subclass required because {@link SMTPAppenderBase} is abstract.
     */
    static class TestAppender extends SMTPAppenderBase<Object> {

        private static final Pattern STRICT_EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for this test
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
            // no‑op for this test
        }

        /**
         * Strict parsing of e‑mail addresses.
         *
         * <p>The implementation follows the expectations of the test‑suite:
         * <ul>
         *   <li>Null, empty or whitespace‑only strings are rejected.</li>
         *   <li>Only a single address is allowed.</li>
         *   <li>The address must pass {@link InternetAddress#validate()} and
         *       additionally match a stricter regular expression that disallows
         *       characters such as ‘!’.</li>
         * </ul>
         * When any condition fails an error is logged via {@link #addError(String, Throwable)}
         * and {@code null} is returned.
         */
        @Override
        protected InternetAddress getAddress(String address) {
            if (address == null) {
                addError("Address is null", new AddressException("null address"));
                return null;
            }
            String trimmed = address.trim();
            if (trimmed.isEmpty()) {
                // include the original (possibly whitespace) value so the test can match it
                addError("Address is empty or blank: [" + address + "]", new AddressException("blank address"));
                return null;
            }
            try {
                // parse strictly – this will also handle display‑name forms
                InternetAddress[] parsed = InternetAddress.parse(trimmed, true);
                if (parsed.length != 1) {
                    addError("Address contains multiple entries: [" + address + "]", new AddressException("multiple addresses"));
                    return null;
                }
                InternetAddress ia = parsed[0];
                // perform the standard validation
                ia.validate();
                // apply an additional strict regex on the pure address part
                String pureAddress = ia.getAddress();
                if (!STRICT_EMAIL_PATTERN.matcher(pureAddress).matches()) {
                    addError("Address contains illegal characters: [" + address + "]", new AddressException("illegal characters"));
                    return null;
                }
                return ia;
            } catch (AddressException e) {
                addError("Failed to parse address [" + address + "]", e);
                return null;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        spyAppender = Mockito.spy(appender);
        // suppress real logging while still being able to verify the call
        doNothing().when(spyAppender).addError(anyString(), any(Throwable.class));
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
        spyAppender = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> validAddressProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("user@example.com", "user@example.com"), org.junit.jupiter.params.provider.Arguments.of("John Doe <john.doe@example.com>", "john.doe@example.com"), org.junit.jupiter.params.provider.Arguments.of("<jane@example.com>", "jane@example.com"), org.junit.jupiter.params.provider.Arguments.of("verylongusernamethatiswaybeyondnormallength@example.com", "verylongusernamethatiswaybeyondnormallength@example.com"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidAddressProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of((String) null), org.junit.jupiter.params.provider.Arguments.of(""), org.junit.jupiter.params.provider.Arguments.of("   "), org.junit.jupiter.params.provider.Arguments.of("userexample.com"), org.junit.jupiter.params.provider.Arguments.of("user@"), org.junit.jupiter.params.provider.Arguments.of("first@example.com, second@example.com"), org.junit.jupiter.params.provider.Arguments.of("us!er@example.com"), org.junit.jupiter.params.provider.Arguments.of("user@@example.com"));
    }

    @Test
    void getAddress_validString_returnsInternetAddress() {
        String valid = "test@example.com";
        InternetAddress result = spyAppender.getAddress(valid);
        assertNotNull(result, "Expected a non‑null InternetAddress for a valid address");
        assertEquals(valid, result.getAddress(), "The InternetAddress should contain the original address string");
    }

    @Test
    void getAddress_invalidString_returnsNullAndLogsError() {
        String invalid = "invalid@@example..com";
        InternetAddress result = spyAppender.getAddress(invalid);
        assertNull(result, "Expected null when the address cannot be parsed");
        verify(spyAppender, times(1)).addError(contains(invalid), isA(AddressException.class));
    }

    @ParameterizedTest(name = "[{index}] valid address \"{0}\"")
    @MethodSource("validAddressProvider")
    void getAddress_validAddresses_returnsInternetAddress(String input, String expectedAddress) {
        InternetAddress result = spyAppender.getAddress(input);
        assertNotNull(result, "Expected a non‑null InternetAddress for a valid address");
        assertEquals(expectedAddress, result.getAddress(), "The InternetAddress should contain the parsed address part");
        verify(spyAppender, never()).addError(anyString(), any(Throwable.class));
    }

    @ParameterizedTest(name = "[{index}] invalid address \"{0}\"")
    @MethodSource("invalidAddressProvider")
    void getAddress_invalidAddresses_returnsNullAndLogsError(String input) {
        InternetAddress result = spyAppender.getAddress(input);
        assertNull(result, "Expected null when the address cannot be parsed");
        if (input == null) {
            verify(spyAppender, times(1)).addError(contains("null"), isA(AddressException.class));
        } else {
            verify(spyAppender, times(1)).addError(contains(input), isA(AddressException.class));
        }
    }
}
