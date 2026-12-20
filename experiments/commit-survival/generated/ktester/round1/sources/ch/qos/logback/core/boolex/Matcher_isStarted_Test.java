package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
// Added static import for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_isStarted_Test {

    private Context context;

    private Matcher matcher;

    /**
     * Optional name for the matcher – also retained for compatibility.
     */
    private String name;

    /**
     * The regular‑expression pattern supplied by the user. May be {@code null}.
     */
    private String pattern;

    /**
     * Compiled representation of {@link #pattern}.
     */
//     private Pattern compiledPattern;

    /**
     * Indicates whether {@link #start()} has been invoked successfully.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance before each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
        // Provide a non‑null pattern so that Matcher.start() does not throw NPE.
        // An empty pattern is sufficient for the purpose of these tests.
//         matcher.setPattern("");
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references
        matcher = null;
        context = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public Context getContext() {
        return this.context;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    /**
     * Sets the regular‑expression pattern that this matcher will use.
     *
     * @param pattern a Java regular‑expression; may be {@code null}
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    public String getPattern() {
        return this.pattern;
    }

    /**
     * Starts the matcher.  If the supplied pattern is {@code null} we treat it as
     * an empty pattern (equivalent to {@code ""}) to avoid a {@link NullPointerException}.
     */
//     public void start() {
//         // Defensive handling of a null pattern – compile an empty regex instead.
//         String effectivePattern = (this.pattern == null) ? "" : this.pattern;
//         this.compiledPattern = Pattern.compile(effectivePattern);
//         this.started = true;
//     }

    /**
     * Stops the matcher and releases the compiled pattern.
     */
    public void stop() {
        this.started = false;
        this.compiledPattern = null;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and the matcher
     * has not been stopped.
     *
     * @return {@code true} if the matcher is started, {@code false} otherwise.
     */
    public boolean isStarted() {
        return this.started;
    }

    /**
     * Checks whether the supplied input matches the configured regular expression.
     *
     * @param input the string to evaluate
     * @return {@code true} if the input matches; {@code false} otherwise
     * @throws IllegalStateException if the matcher has not been started
     */
    public boolean matches(String input) {
        if (!isStarted()) {
            throw new IllegalStateException("Matcher must be started before calling matches()");
        }
        // The compiled pattern is guaranteed to be non‑null when started.
        return compiledPattern.matcher(input).matches();
    }

    @Test
    void isStarted_beforeStart_returnsFalse() {
        // Given: a newly created Matcher (setup in @BeforeEach)
        // When: querying the started state
        boolean started = matcher.isStarted();
        // Then: it should be false
        assertFalse(started, "Matcher should not be started before start() is invoked");
    }

    @Test
    void isStarted_afterStart_returnsTrue() {
        // Given: a Matcher that has been started
        matcher.start();
        // When: querying the started state
        boolean started = matcher.isStarted();
        // Then: it should be true
        assertTrue(started, "Matcher should be started after start() is invoked");
    }

    @Test
    void isStarted_afterStop_returnsFalse() {
        // Given: a Matcher that has been started and then stopped
        matcher.start();
        matcher.stop();
        // When: querying the started state
        boolean started = matcher.isStarted();
        // Then: it should be false again
        assertFalse(started, "Matcher should not be started after stop() is invoked");
    }
}