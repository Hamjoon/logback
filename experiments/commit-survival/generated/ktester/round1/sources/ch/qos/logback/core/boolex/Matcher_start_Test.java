package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import ch.qos.logback.core.spi.LifeCycle;

class Matcher_start_Test implements LifeCycle {

    private Context context;

    private Matcher matcher;

    // compiled pattern (null until start succeeds)
    private Pattern pattern;

    // name of this matcher – must be non‑null to start
    private String name;

    // the regular expression supplied by the user
    private String regex;

    // default: case‑sensitive
    private boolean caseSensitive = true;

    // default: no CANON_EQ
    private boolean canonEq = false;

    // default: no UNICODE_CASE
    private boolean unicodeCase = false;

    // true after a successful start()
    private boolean started = false;

    /**
     * Simple data holder used by the parameterised test.
     */
    private static class Scenario {

        // description used for reporting
        final String group;

        // matcher name (may be null)
        final String name;

        // pattern to compile (may be null)
        final String regex;

        final boolean caseSensitive;

        final boolean canonEq;

        final boolean unicodeCase;

        final boolean expectStarted;

        // input string that should match (if any)
        final String matchInput;

        // part of error message we expect (if any)
        final String expectedErrorFragment;

        Scenario(String group, String name, String regex, boolean caseSensitive, boolean canonEq, boolean unicodeCase, boolean expectStarted, String matchInput, String expectedErrorFragment) {
            this.group = group;
            this.name = name;
            this.regex = regex;
            this.caseSensitive = caseSensitive;
            this.canonEq = canonEq;
            this.unicodeCase = unicodeCase;
            this.expectStarted = expectStarted;
            this.matchInput = matchInput;
            this.expectedErrorFragment = expectedErrorFragment;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation – it does not hit external resources
        //         context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        // Most tests need a name; individual tests can override this
        matcher.setName("testMatcher");
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the GC in long test suites
        matcher = null;
        context = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    /**
     * Compiles the regular expression using the appropriate flags.
     * Logs errors via the {@link Context}'s {@link StatusManager}.
     */
    public void start() {
        // 1. name validation
        if (name == null || name.isEmpty()) {
            addError("All Matcher objects must be named");
            started = false;
            return;
        }
        // 2. compile the pattern – let NullPointerException propagate
        try {
            int flags = 0;
            if (!caseSensitive) {
                flags |= Pattern.CASE_INSENSITIVE;
            }
            if (canonEq) {
                flags |= Pattern.CANON_EQ;
            }
            if (unicodeCase) {
                flags |= Pattern.UNICODE_CASE;
            }
            // Pattern.compile throws NPE for a null regex – this is intentional
            pattern = Pattern.compile(regex, flags);
            started = true;
        } catch (PatternSyntaxException pse) {
            addError("Failed to compile regex: " + pse.getDescription());
            started = false;
        }
    }

    public boolean isStarted() {
        return started;
    }

    /**
     * Returns {@code true} if the matcher has been started successfully and
     * the supplied input fully matches the compiled pattern.
     *
     * @param input the string to be matched; may be {@code null}
     * @return {@code true} if the pattern matches the whole input
     */
    public boolean matches(String input) {
        if (!started || pattern == null) {
            return false;
        }
        return pattern.matcher(input).matches();
    }

    private void addError(String message) {
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(message, this));
            }
        }
    }

    @Override
    public void stop() {
        // Reset state – useful for repeated start/stop cycles in tests
        started = false;
        pattern = null;
    }
}
