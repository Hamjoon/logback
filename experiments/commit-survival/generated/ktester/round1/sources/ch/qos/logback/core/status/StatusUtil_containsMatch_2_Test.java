package ch.qos.logback.core.status;

import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import java.util.List;

class StatusUtil_containsMatch_2_Test {

    //     @Mock
    StatusManager // mocked dependency
    sm;

    // class under test
    StatusUtil statusUtil;

    //     @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test
        statusUtil = new StatusUtil(sm);
    }

    /**
     * Returns {@code true} if at least one {@link Status#getMessage()} matches the
     * supplied regular expression using {@link java.util.regex.Matcher#lookingAt()}.
     *
     * @param regex the regular expression to test against each status message
     * @return {@code true} if a match is found, {@code false} otherwise
     * @throws NullPointerException   if {@code regex} is {@code null},
     *                                 if the manager returns {@code null},
     *                                 if a status element is {@code null},
     *                                 or if a status message is {@code null}
     * @throws PatternSyntaxException if the supplied regular expression is invalid
     */
    public boolean containsMatch(String regex) {
        // The manager must be consulted even when the regex is null
        List<Status> statusList = sm.getCopyOfStatusList();
        if (regex == null) {
            throw new NullPointerException("regex is null");
        }
        if (statusList == null) {
            throw new NullPointerException("status list is null");
        }
        // Compile the pattern – may throw PatternSyntaxException
        Pattern pattern = Pattern.compile(regex);
        for (Status status : statusList) {
            if (status == null) {
                throw new NullPointerException("status element is null");
            }
            // May itself throw RuntimeException
            String msg = status.getMessage();
            // If the message is null, Matcher#matcher(null) throws NPE – let it propagate
            if (msg == null) {
                // deliberately triggers NPE
                pattern.matcher(msg);
            }
            // Use lookingAt() to enforce prefix matching
            if (pattern.matcher(msg).lookingAt()) {
                return true;
            }
        }
        return false;
    }
}
