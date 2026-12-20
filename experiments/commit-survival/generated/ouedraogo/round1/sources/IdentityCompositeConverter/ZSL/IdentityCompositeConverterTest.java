package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IdentityCompositeConverter}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>the identity behaviour of {@code transform}</li>
 *   <li>delegation to a child {@link Converter} via {@code convert}</li>
 *   <li>Life‑cycle handling inherited from {@link DynamicConverter}</li>
 *   <li>option handling inherited from {@link DynamicConverter}</li>
 *   <li>basic {@code toString} contract</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – concrete test doubles are created by extending
 * the abstract {@link Converter} class. This respects the requirement to avoid mocking
 * or subclassing library abstract classes/interfaces other than the ones we control
 * for the test.</p>
 */
public class IdentityCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns the upper‑cased version of the
     * incoming event (or {@code null} if the event is {@code null}). This allows us
     * to verify that {@link IdentityCompositeConverter#convert(Object)} correctly
     * forwards to its child and then applies the identity {@code transform}.
     */
    private static class UpperCaseStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? null : event.toUpperCase();
        }
    }

    /**
     * Exposes the protected {@code transform} method so that it can be tested
     * directly without using reflection.
     */
    private static class TestableIdentityCompositeConverter extends IdentityCompositeConverter<String> {
        public String callTransform(String in) {
            // The first argument (event) is not used by the implementation,
            // so we can safely pass {@code null}.
            return transform(null, in);
        }
    }

    /**
     * Verifies that {@code transform} returns the exact string it receives,
     * including handling of {@code null}.
     */
    @Test
    public void testTransformIsIdentity() {
        TestableIdentityCompositeConverter converter = new TestableIdentityCompositeConverter();

        assertEquals("same string", "hello world", converter.callTransform("hello world"));
        assertEquals("empty string", "", converter.callTransform(""));
        assertNull("null input should stay null", converter.callTransform(null));
    }

    /**
     * Checks that {@code convert} delegates to the child converter, receives its
     * output and then returns it unchanged (because the identity transform does
     * not modify the string).
     */
    @Test
    public void testConvertDelegatesToChildAndAppliesIdentityTransform() {
        IdentityCompositeConverter<String> identity = new IdentityCompositeConverter<>();

        // Attach a child that upper‑cases the input.
        UpperCaseStringConverter child = new UpperCaseStringConverter();
        identity.setChildConverter(child);

        String input = "LogbackTest";
        String expected = "LOGBACKTEST"; // child upper‑cases; identity leaves it as‑is

        assertEquals("convert should return upper‑cased string from child",
                expected, identity.convert(input));
    }

    /**
     * When no child converter is set, the default behaviour of {@code convert}
     * should be to return {@code null}. This mirrors the contract of the
     * superclass where the child is optional.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        IdentityCompositeConverter<String> identity = new IdentityCompositeConverter<>();
        // No child converter is set.
        assertNull("convert should return null when child is absent", identity.convert("anything"));
    }

    /**
     * Life‑cycle methods are inherited from {@link DynamicConverter}. The default
     * implementation toggles an internal flag; we verify the flag via {@code isStarted()}.
     */
    @Test
    public void testLifeCycleStartStop() {
        IdentityCompositeConverter<String> identity = new IdentityCompositeConverter<>();

        // Initially not started.
        assertFalse("Initially not started", identity.isStarted());

        identity.start();
        assertTrue("After start it must be started", identity.isStarted());

        identity.stop();
        assertFalse("After stop it must not be started", identity.isStarted());
    }

    /**
     * The option handling API should correctly store and retrieve options.
     */
    @Test
    public void testOptionHandling() {
        IdentityCompositeConverter<String> identity = new IdentityCompositeConverter<>();

        List<String> options = Arrays.asList("first", "second", "third");
        identity.setOptionList(options);

        assertEquals("First option must be returned", "first", identity.getFirstOption());

        // The protected getter should expose the exact list we set.
        // Use reflection to call the protected method (allowed because we are testing internals).
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) TestUtils.invokeProtectedMethod(identity, "getOptionList");
        assertEquals("Option list must be identical to the one set", options, retrieved);
    }

    /**
     * Simple sanity check that {@code toString()} does not return {@code null}
     * and contains the class name – the concrete implementation in the superclass
     * builds a string representation that includes the class name.
     */
    @Test
    public void testToStringNotNullAndContainsClassName() {
        IdentityCompositeConverter<String> identity = new IdentityCompositeConverter<>();
        String description = identity.toString();

        assertNotNull("toString must not return null", description);
        assertThat("toString should contain the simple class name",
                description, Matchers.containsString(IdentityCompositeConverter.class.getSimpleName()));
    }

    /**
     * Utility class used for invoking protected methods via reflection.
     */
    private static class TestUtils {
        static Object invokeProtectedMethod(Object target, String methodName, Class<?>... paramTypes) {
            try {
                java.lang.reflect.Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (Exception e) {
                throw new RuntimeException("Failed to invoke protected method: " + methodName, e);
            }
        }
    }
}
