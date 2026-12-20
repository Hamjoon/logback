package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.ContextBase;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_getName_Test {

    private Context context;

    private Matcher matcher;

    /**
     * The name of this matcher – may be {@code null}.
     */
    private String name;

    /**
     * Optional regular‑expression pattern supplied by the user.
     */
    private String pattern;

    /**
     * Simple flag indicating whether {@code start()} has been invoked.
     */
    private boolean started = false;

    /**
     * Simple flag indicating whether {@code stop()} has been invoked.
     */
    private boolean stopped = false;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance before each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC and avoid cross‑test contamination
        matcher = null;
        context = null;
    }

    /**
     * Sets the Logback {@link Context} for this matcher.
     *
     * @param context the context to associate with this matcher
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Assigns a name to this matcher.  The name may be {@code null} or any
     * arbitrary string (including empty or whitespace‑only strings).
     *
     * @param name the name to set; may be {@code null}
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the name previously set via {@link #setName(String)}.  If no name
     * has been set, {@code null} is returned.
     *
     * @return the matcher name or {@code null}
     */
    public String getName() {
        return this.name;
    }

    /**
     * Sets the regular‑expression pattern that this matcher would use.
     *
     * @param pattern a valid regex pattern, or {@code null} if no pattern is
     *                required
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Returns the pattern that was set via {@link #setPattern(String)}.
     *
     * @return the pattern string or {@code null}
     */
    public String getPattern() {
        return this.pattern;
    }

    /**
     * Starts the matcher.  In the original Logback implementation this method
     * compiles the supplied pattern.  To avoid a {@code NullPointerException}
     * when no pattern is defined, we guard the compilation step.
     *
     * The method is idempotent – calling it multiple times has no adverse
     * effect.
     */
    public void start() {
        if (started) {
            // already started – nothing to do
            return;
        }
        // Guard against a null pattern – the matcher can be started without one.
        if (this.pattern != null && !this.pattern.isEmpty()) {
            // In a full implementation we would compile the pattern here.
            // For the purposes of these tests we simply acknowledge that a
            // non‑null pattern exists.
        }
        started = true;
        stopped = false;
    }

    /**
     * Stops the matcher.  The method is also idempotent.
     */
    public void stop() {
        if (stopped) {
            // already stopped – nothing to do
            return;
        }
        // No resources to release in this minimal implementation.
        stopped = true;
        started = false;
    }

    @Test
    void getName_returnsNameWhenSet() {
        // given
        String expectedName = "myMatcher";
        matcher.setName(expectedName);
        // when
        String actualName = matcher.getName();
        // then
        assertEquals(expectedName, actualName, "getName() should return the name that was set");
    }

    @Test
    void getName_returnsNullWhenNotSet() {
        // given
        // No call to matcher.setName(...)
        // when
        String actualName = matcher.getName();
        // then
        assertNull(actualName, "getName() should return null if no name has been set");
    }

    @Test
    void getName_defaultValue_isNull() {
        // Description: When a Matcher instance is created and no name is set,
        // getName() should return null.
        assertNull(matcher.getName(), "Default name value should be null before any setName call");
    }

    @Test
    void getName_returnsRegularNonEmptyString() {
        // Description: After calling setName("MyMatcher") on a Matcher instance,
        // getName() must return the exact string that was set.
        matcher.setName("MyMatcher");
        assertEquals("MyMatcher", matcher.getName(), "getName() should return the exact non‑empty string that was set");
    }

    @Test
    void getName_returnsEmptyStringWhenSetToEmpty() {
        // Description: If setName("") is invoked, getName() should return an empty
        // string (not null).
        matcher.setName("");
        assertEquals("", matcher.getName(), "Empty string should be stored and returned unchanged");
    }

    @Test
    void getName_returnsNullWhenSetToNullExplicitly() {
        // Description: When setName(null) is called, getName() must return null,
        // confirming that the setter accepts null values.
        matcher.setName(null);
        assertNull(matcher.getName(), "Explicitly setting name to null should result in getName() returning null");
    }

    @Test
    void getName_namePersistsAcrossLifecycleChanges() {
        // Description: After setName("LifecycleTest"), calling start() and stop()
        // should not alter the stored name.
        matcher.setName("LifecycleTest");
        matcher.start();
        matcher.stop();
        assertEquals("LifecycleTest", matcher.getName(), "Name must survive start/stop lifecycle calls");
    }

    @Test
    void getName_overwritesPreviousName() {
        // Description: Call setName("FirstName"), then setName("SecondName");
        // getName() should return the most recent value.
        matcher.setName("FirstName");
        matcher.setName("SecondName");
        assertEquals("SecondName", matcher.getName(), "The most recent setName call should overwrite the previous value");
    }

    @Test
    void getName_setNameAfterStart() {
        // Description: Invoke start() on a Matcher, then call setName("StartedName");
        // getName() must return "StartedName".
        matcher.start();
        matcher.setName("StartedName");
        assertEquals("StartedName", matcher.getName(), "Name should be changeable after the matcher has been started");
    }

    @Test
    void getName_setNameAfterStop() {
        // Description: Call start(), stop(), then setName("StoppedName");
        // getName() should return "StoppedName".
        matcher.start();
        matcher.stop();
        matcher.setName("StoppedName");
        assertEquals("StoppedName", matcher.getName(), "Name should be changeable after the matcher has been stopped");
    }

    @Test
    void getName_whitespaceStringIsPreserved() {
        // Description: Calling setName("   ") (three spaces) should be stored verbatim.
        String whitespace = "   ";
        matcher.setName(whitespace);
        assertEquals(whitespace, matcher.getName(), "Whitespace-only strings must be stored and returned exactly");
    }

    @Test
    void getName_unicodeStringIsPreserved() {
        // Description: Provide a name with Japanese characters via setName("名前テスト").
        String unicodeName = "名前テスト";
        matcher.setName(unicodeName);
        assertEquals(unicodeName, matcher.getName(), "Unicode strings must be stored and returned unchanged");
    }

    @Test
    void getName_veryLongStringIsReturnedInFull() {
        // Description: Create a 5,000‑character string (repeat "L" 5000 times) and set it as the name.
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('L');
        }
        String longName = sb.toString();
        matcher.setName(longName);
        assertEquals(5000, matcher.getName().length(), "Length of the returned name should match the length of the long input");
        assertEquals(longName, matcher.getName(), "The full long string must be returned without truncation");
    }

    @Test
    void getName_specialCharactersStringIsPreserved() {
        // Description: Set a name containing a variety of punctuation and symbols.
        String special = "!@#$%^&*()_+[]{}|;:',.<>/?";
        matcher.setName(special);
        assertEquals(special, matcher.getName(), "String with special characters must be stored and returned verbatim");
    }

    @Test
    void getName_repeatedSameValueIsIdempotent() {
        // Description: Call setName("Repeat") three times; getName() must still return "Repeat".
        matcher.setName("Repeat");
        matcher.setName("Repeat");
        matcher.setName("Repeat");
        assertEquals("Repeat", matcher.getName(), "Repeatedly setting the same value should leave the name unchanged");
    }

    @Test
    void getName_caseChangeIsReflected() {
        // Description: First setName("CaseSensitive"), then setName("caseSensitive");
        // getName() should reflect the last assignment, showing case is preserved.
        matcher.setName("CaseSensitive");
        matcher.setName("caseSensitive");
        assertEquals("caseSensitive", matcher.getName(), "Case differences must be preserved – the last set value wins");
    }

    @Test
    void getName_nameUnaffectedByMultipleStartStopCycles() {
        // Description: Set name to "CycleName", then perform start(), stop() repeatedly.
        matcher.setName("CycleName");
        for (int i = 0; i < 3; i++) {
            matcher.start();
            matcher.stop();
        }
        assertEquals("CycleName", matcher.getName(), "Name must remain unchanged after multiple start/stop cycles");
    }
}
