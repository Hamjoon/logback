package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link ScanException}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with only a message.</li>
 *   <li>Construction with a message and a root cause.</li>
 *   <li>Behaviour of {@link ScanException#getCause()} versus {@link Throwable#getCause()}.</li>
 *   <li>Handling of {@code null} arguments.</li>
 *   <li>Inheritance from {@link Exception}.</li>
 * </ul>
 */
public class ScanExceptionTest {

    /**
     * Verify that the constructor accepting only a message stores the message
     * correctly, returns {@code null} for the custom cause, and that the
     * standard {@link Throwable#getCause()} is also {@code null}.
     */
    @Test
    public void testMessageOnlyConstructor() {
        String expectedMessage = "simple error message";

        ScanException ex = new ScanException(expectedMessage);

        // Message should be stored in the superclass (Throwable)
        assertThat(ex.getMessage(), is(expectedMessage));

        // The custom cause field defined in ScanException must be null
        assertNull("Custom cause field should be null", ex.getCause());

        // The standard Throwable cause (which would be set via super(..., cause))
        // must also be null because the constructor does not delegate it.
        assertNull("Superclass cause should be null", ((Throwable) ex).getCause());

        // Verify that the exception is an instance of Exception
        assertTrue("ScanException should be an Exception", ex instanceof Exception);
    }

    /**
     * Verify that the constructor accepting a message and a root cause stores
     * both values correctly. The custom {@code getCause()} should return the
     * supplied root cause, while {@link Throwable#getCause()} remains {@code null}
     * because the parent constructor is not used.
     */
    @Test
    public void testMessageAndCauseConstructor() {
        String expectedMessage = "error with root cause";
        Throwable rootCause = new IllegalArgumentException("illegal argument");

        ScanException ex = new ScanException(expectedMessage, rootCause);

        // Message handling is unchanged
        assertThat(ex.getMessage(), is(expectedMessage));

        // Our overridden getCause() must return the supplied root cause
        assertSame("Custom getCause() should return the supplied root cause",
                rootCause, ex.getCause());

        // The superclass cause must still be null (no delegation to super)
        assertNull("Superclass cause should be null despite passing root cause",
                ((Throwable) ex).getCause());
    }

    /**
     * Edge‑case test where both arguments are {@code null}.
     * Ensures that the class does not throw NPE during construction and
     * that the getters behave as expected.
     */
    @Test
    public void testNullArguments() {
        ScanException ex = new ScanException(null, null);

        // Message may be null
        assertNull("Message should be null when constructed with null", ex.getMessage());

        // Custom cause field must be null
        assertNull("Custom cause should be null when constructed with null root cause", ex.getCause());

        // Superclass cause also null
        assertNull("Superclass cause should be null", ((Throwable) ex).getCause());
    }

    /**
     * Ensure that the {@code cause} field is independent of the
     * {@link Throwable#getCause()} hierarchy. Changing the supplied
     * cause after construction must not affect the exception's stored cause.
     */
    @Test
    public void testCauseImmutabilityAfterConstruction() {
        Throwable mutableCause = new RuntimeException("initial");
        ScanException ex = new ScanException("test", mutableCause);

        // Verify initial state
        assertSame(mutableCause, ex.getCause());

        // Change the external reference
        mutableCause = new RuntimeException("changed");

        // The exception must still hold the original cause
        assertThat(ex.getCause().getMessage(), is("initial"));
    }

    /**
     * Verify that the class respects the contract of {@link java.io.Serializable}
     * regarding the serialVersionUID field. While we cannot directly test the
     * value, we can ensure that serialization does not throw an exception.
     */
    @Test
    public void testSerializationCompatibility() throws Exception {
        ScanException original = new ScanException("serializable test", new NullPointerException());

        // Serialize
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(baos)) {
            out.writeObject(original);
        }

        // Deserialize
        ScanException deserialized;
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (ScanException) in.readObject();
        }

        // Verify that message and custom cause survive the round‑trip
        assertThat(deserialized.getMessage(), is(original.getMessage()));
        assertNotNull(deserialized.getCause());
        assertThat(deserialized.getCause().getClass(), is(NullPointerException.class));
    }
}
