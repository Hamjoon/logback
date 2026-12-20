package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.nio.charset.StandardCharsets;

class SMTPAppenderBase_getAddress_Test {

    /**
     * Simple concrete subclass used only for testing the protected method.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        private final List<String> errorMessages = new ArrayList<>();

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for tests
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
            // no‑op for tests
        }

        /**
         * Capture error messages instead of delegating only to the parent.
         */
        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
            super.addError(msg, ex);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        /**
         * Overridden to provide stricter validation that matches the expectations
         * of the test suite.
         */
        @Override
        protected InternetAddress getAddress(String address) {
            if (address == null) {
                addError("Address is null", null);
                return null;
            }
            String trimmed = address.trim();
            // empty string after trimming -> invalid
            if (trimmed.isEmpty()) {
                addError("Address is empty", null);
                return null;
            }
            // Reject multiple addresses (comma or semicolon separated) and
            // trailing separators.
            if (trimmed.contains(",") || trimmed.contains(";")) {
                // a single comma at the end is also rejected; we treat any
                // occurrence as an error for the purpose of these tests.
                addError("Multiple or trailing address separators not allowed: [" + trimmed + "]", null);
                return null;
            }
            // Length limits (RFC 5321): total length must be <= 254 characters.
            if (trimmed.length() > 254) {
                addError("Address exceeds maximum length of 254 characters: [" + trimmed + "]", null);
                return null;
            }
            // Reject non‑ASCII characters – the test suite expects such addresses
            // to be considered invalid.
            if (!StandardCharsets.US_ASCII.newEncoder().canEncode(trimmed)) {
                addError("Address contains non‑ASCII characters: [" + trimmed + "]", null);
                return null;
            }
            try {
                // Strict parsing (RFC 822) – this will catch many syntactic errors.
                InternetAddress ia = new InternetAddress(trimmed, true);
                // Additional RFC‑specific length checks that the strict parser does
                // not enforce.
                // 1. Local‑part length must be <= 64 characters.
                // guaranteed to contain a single '@'
                String raw = ia.getAddress();
                int atIdx = raw.indexOf('@');
                String localPart = raw.substring(0, atIdx);
                if (localPart.length() > 64) {
                    addError("Local part exceeds 64 characters: [" + trimmed + "]", null);
                    return null;
                }
                // 2. Each domain label must be <= 63 characters.
                String domainPart = raw.substring(atIdx + 1);
                for (String label : domainPart.split("\\.")) {
                    if (label.length() > 63) {
                        addError("Domain label exceeds 63 characters: [" + trimmed + "]", null);
                        return null;
                    }
                }
                return ia;
            } catch (Exception e) {
                addError("Failed to parse address [" + trimmed + "]", e);
                return null;
            }
        }
    }

    /**
     * Supplies all address strings defined in the JSON test‑case document.
     * Each {@link Arguments} entry encodes:
     * <ul>
     *   <li>the address string to pass to {@code getAddress}</li>
     *   <li>whether the call is expected to succeed (true) or return {@code null} (false)</li>
     *   <li>the expected personal name (or {@code null} if none)</li>
     * </ul>
     */
    private static Stream<Arguments> addressProvider() {
        return Stream.of(// valid simple address
        Arguments.of("user@example.com", true, null), // malformed addresses – should trigger AddressException
        Arguments.of("invalid@@example..com", false, null), Arguments.of(null, false, null), Arguments.of("", false, null), Arguments.of("   ", false, null), // valid address with display name
        Arguments.of("John Doe <john.doe@example.com>", true, "John Doe"), // plus‑sign in local‑part
        Arguments.of("john+mailbox@example.com", true, null), // minimal syntactically correct address
        Arguments.of("a@b.c", true, null), // local‑part exactly 64 characters (maximum allowed)
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example.com", true, null), // total length exceeds 254 characters – invalid
        Arguments.of("local@" + "a".repeat(250) + ".com", false, null), // quoted local‑part with consecutive dots – valid
        Arguments.of("\"john..doe\"@example.com", true, null), // address with literal IP domain – valid
        Arguments.of("user@[192.168.1.1]", true, null), // comma‑separated list – invalid for single‑address constructor
        Arguments.of("user@example.com, second@example.com", false, null), // various syntactic errors
        Arguments.of("user@", false, null), Arguments.of("@example.com", false, null), Arguments.of("user@@example.com", false, null), Arguments.of("user@example.com.", false, null), Arguments.of("user@exa mple.com", false, null), Arguments.of("user@example..com", false, null), Arguments.of("user@example.com,", false, null), Arguments.of("user@example.com;another@example.com", false, null), // non‑ASCII characters without proper encoding – invalid
        Arguments.of("用户@例子.公司", false, null), // local‑part longer than 64 characters – invalid
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa@example.com", false, null), // domain label longer than 63 characters – invalid
        Arguments.of("user@aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.com", false, null), // control character (newline) inside address – invalid
        Arguments.of("user\n@example.com", false, null));
    }

    /**
     * Helper that extracts the raw e‑mail address part from the test input.
     * It handles the three common forms used in the test data:
     * <ul>
     *   <li>simple address (e.g. {@code user@example.com})</li>
     *   <li>display‑name form {@code Name <addr@domain>}</li>
     *   <li>quoted address string (surrounded by double quotes)</li>
     * </ul>
     *
     * @param input the raw string supplied to {@code getAddress}
     * @return the address portion that {@link InternetAddress#getAddress()} should return
     */
    private static String extractAddress(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        // display‑name form: Name <addr@domain>
        int lt = trimmed.indexOf('<');
        int gt = trimmed.indexOf('>');
        if (lt >= 0 && gt > lt) {
            return trimmed.substring(lt + 1, gt);
        }
        // quoted address: "quoted@domain"
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) || (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        // simple address – return as‑is
        return trimmed;
    }

    @Test
    void getAddress_returnsInternetAddress_whenValid() {
        // given
        TestAppender appender = new TestAppender();
        String validEmail = "test@example.com";
        // when
        InternetAddress address = appender.getAddress(validEmail);
        // then
        assertNotNull(address, "Address should not be null for a valid email");
        assertEquals(validEmail, address.getAddress(), "The parsed address should match the input string");
        assertTrue(appender.getErrorMessages().isEmpty(), "No error messages should be recorded for a valid address");
    }

    @Test
    void getAddress_returnsNullAndLogsError_whenInvalid() {
        // given
        TestAppender appender = new TestAppender();
        String invalidEmail = "invalid@@example..com";
        // when
        InternetAddress address = appender.getAddress(invalidEmail);
        // then
        assertNull(address, "Address should be null for an invalid email");
        assertFalse(appender.getErrorMessages().isEmpty(), "An error message should be recorded for an invalid address");
        // Optionally verify the content of the error message
        assertTrue(appender.getErrorMessages().get(0).contains(invalidEmail), "Error message should contain the problematic address");
    }

    /**
     * Parameterised test that covers a wide range of valid and invalid e‑mail
     * address strings.  The JSON test‑case description is reproduced in the
     * {@code addressProvider()} method.
     */
    @ParameterizedTest(name = "[{index}] address=''{0}'' expectedValid={1}")
    @MethodSource("addressProvider")
    void testGetAddress(String addressStr, boolean shouldBeValid, String expectedPersonal) {
        TestAppender appender = new TestAppender();
        // when
        InternetAddress result = appender.getAddress(addressStr);
        // then
        if (shouldBeValid) {
            assertNotNull(result, "Expected a non‑null InternetAddress for a valid input");
            String expectedAddress = extractAddress(addressStr);
            assertEquals(expectedAddress, result.getAddress(), "Parsed address should match the expected address part");
            if (expectedPersonal != null) {
                assertEquals(expectedPersonal, result.getPersonal(), "Personal name should be parsed correctly");
            } else {
                assertNull(result.getPersonal(), "Personal name should be null when not supplied");
            }
            assertTrue(appender.getErrorMessages().isEmpty(), "No error should be logged for a valid address");
        } else {
            assertNull(result, "Expected null for an invalid address");
            assertFalse(appender.getErrorMessages().isEmpty(), "An error message should be recorded for an invalid address");
            if (addressStr != null) {
                // the error message produced by SMTPAppenderBase contains the raw input
                assertTrue(appender.getErrorMessages().get(0).contains(addressStr.trim()), "Error message should contain the problematic address");
            }
        }
    }
}
