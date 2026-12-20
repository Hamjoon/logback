package ch.qos.logback.core.joran.event;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.xml.sax.helpers.AttributesImpl;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributes_Test {

    private static final String NAMESPACE_URI = "http://example.com/ns";
    private static final String LOCAL_NAME = "testElement";
    private static final String QNAME = "ns:testElement";

    private ElementPath elementPath;
    private AttributesImpl originalAttributes;
    private StartEvent startEvent;

    @Mock
    private Locator locator;   // Mockito will provide a mock instance

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a simple ElementPath (empty is fine for this test)
        elementPath = new ElementPath();

        // Prepare the original Attributes instance with a single attribute
        originalAttributes = new AttributesImpl();
        // uri, localName, qName, type, value
        originalAttributes.addAttribute("", "", "attr", "CDATA", "value");

        // Create the StartEvent instance using the package‑private constructor
        startEvent = new StartEvent(elementPath, NAMESPACE_URI, LOCAL_NAME, QNAME,
                originalAttributes, locator);
    }

    /**
     * Supplies arguments for {@link #getAttributes_returnsSuppliedInstance}.
     *
     * <p>Two cases are provided:
     * <ul>
     *   <li>A non‑null {@link AttributesImpl} with a single attribute ("foo"=&gt;"bar").</li>
     *   <li>A {@code null} reference.</li>
     * </ul>
     */
    private static Stream<Arguments> provideAttributesForGetAttributes() {
        // Case 1 – non‑null AttributesImpl with one attribute
        AttributesImpl attrsWithOne = new AttributesImpl();
        attrsWithOne.addAttribute("", "", "foo", "CDATA", "bar");

        // Case 2 – null attributes
        Attributes nullAttrs = null;

        return Stream.of(
                Arguments.of(attrsWithOne, "AttributesImpl with one entry",
                        "Verify that a populated AttributesImpl is returned unchanged"),
                Arguments.of(nullAttrs, "null",
                        "Verify that a null attributes argument results in null return"));
    }

    @Test
    void getAttributes_returnsCopyWithSameContent() {
        // When
        Attributes attrsFromEvent = startEvent.getAttributes();

        // Then – the returned object should contain the same attribute data
        assertNotNull(attrsFromEvent, "Returned attributes should not be null");
        assertEquals(1, attrsFromEvent.getLength(), "Attribute count should match the original");
        assertEquals("value", attrsFromEvent.getValue("attr"), "Attribute value should be preserved");

        // The returned Attributes should be a copy, not the same instance
        assertNotSame(originalAttributes, attrsFromEvent,
                "StartEvent should store a copy of the supplied Attributes");

        // Modifying the original after construction must not affect the stored copy
        originalAttributes.addAttribute("", "", "newAttr", "CDATA", "newValue");
        assertEquals(1, attrsFromEvent.getLength(),
                "Modifying the original Attributes after construction must not change the stored copy");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "StartEvent.getAttributes" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => description={2}")
    @MethodSource("provideAttributesForGetAttributes")
    void getAttributes_returnsSuppliedInstance(Attributes suppliedAttributes,
                                               String expectedDescription,
                                               String testDescription) {
        // Arrange – create a StartEvent with the supplied Attributes instance
        StartEvent se = new StartEvent(elementPath, NAMESPACE_URI, LOCAL_NAME, QNAME,
                suppliedAttributes, locator);

        // Act – invoke the method under test
        Attributes result = se.getAttributes();

        // Assert – reference equality (or null) and content
        if (suppliedAttributes == null) {
            assertNull(result, "When constructor receives null, getAttributes() must return null");
        } else {
            // Reference equality is required by the specification
            assertSame(suppliedAttributes, result,
                    "StartEvent should return the exact Attributes instance supplied to the constructor");
            // Additional sanity check: the content of the returned object matches the original
            assertEquals(suppliedAttributes.getLength(), result.getLength(),
                    "Returned Attributes should have the same number of entries");
        }
    }

    /* --------------------------------------------------------------
     *  Test for the "StartEvent.getAttributes_emptyAttributes" group
     * -------------------------------------------------------------- */
    @Test
    void getAttributes_emptyAttributes_returnsSameEmptyInstance() {
        // Arrange – create an empty AttributesImpl
        AttributesImpl emptyAttributes = new AttributesImpl();
        StartEvent se = new StartEvent(elementPath, NAMESPACE_URI, LOCAL_NAME, QNAME,
                emptyAttributes, locator);

        // Act
        Attributes result = se.getAttributes();

        // Assert – the same (empty) instance is returned
        assertSame(emptyAttributes, result,
                "When constructed with an empty AttributesImpl, getAttributes() must return that exact instance");
        assertEquals(0, result.getLength(),
                "The returned empty Attributes should contain zero attribute entries");
    }
}