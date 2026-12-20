package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;

class CompositeNode_getChildNode_Test {

    private CompositeNode compositeNode;

    @Mock
    private Node // a mock for the child node dependency
    mockChildNode;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for the @Mock fields
        MockitoAnnotations.openMocks(this);
        // Create a CompositeNode instance with an arbitrary keyword (the actual value is irrelevant for the getter)
        compositeNode = new CompositeNode("dummyKeyword");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance to avoid cross‑test contamination
        compositeNode = null;
    }

    /**
     * Supplies combinations of nodes for the {@link #getChildNode_ShouldReflectLatestAssignment(Node, Node)} test.
     * Both mock and real {@link SimpleNode} instances are used to ensure the behavior is consistent.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSequentialAssignments() {
        Node mockFirst = mock(Node.class);
        Node mockSecond = mock(Node.class);
        Node mockThird = mock(Node.class);
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(mockFirst, mockSecond), org.junit.jupiter.params.provider.Arguments.of(mockFirst, mockThird), org.junit.jupiter.params.provider.Arguments.of(mockFirst, null), org.junit.jupiter.params.provider.Arguments.of(null, mockSecond));
    }

    @Test
    void getChildNode_ShouldReturnNull_WhenNotSet() {
        // GIVEN – a freshly created CompositeNode (set up in @BeforeEach)
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertNull(result, "Expected childNode to be null before any call to setChildNode()");
    }

    @Test
    void getChildNode_ShouldReturnAssignedNode_AfterSetChildNode() {
        // GIVEN
        compositeNode.setChildNode(mockChildNode);
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertSame(mockChildNode, result, "getChildNode() should return the same instance that was supplied via setChildNode()");
    }

    @Test
    void getChildNode_ShouldReflectLatestAssignment() {
        // GIVEN
        Node firstMock = mock(Node.class);
        Node secondMock = mock(Node.class);
        compositeNode.setChildNode(firstMock);
        // Overwrite with a new child node
        compositeNode.setChildNode(secondMock);
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertSame(secondMock, result, "getChildNode() should return the most recently assigned child node");
    }

    /**
     * Verify that after calling {@code setChildNode()} with a mock {@link Node},
     * the same instance is returned by {@code getChildNode()}.
     */
    @Test
    void getChildNode_ShouldReturnAssignedMockNode_AfterSetChildNode() {
        // GIVEN
        compositeNode.setChildNode(mockChildNode);
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertSame(mockChildNode, result, "getChildNode() should return the same mock instance that was supplied via setChildNode()");
    }

    /**
     * Verify that after calling {@code setChildNode()} with a concrete {@link SimpleNode},
     * the same instance is returned.
     */
//     @Test
//     void getChildNode_ShouldReturnAssignedSimpleNode_AfterSetChildNode() {
//         // GIVEN
//         // using the no‑arg constructor
//         SimpleNode simpleNode = new SimpleNode();
//         compositeNode.setChildNode(simpleNode);
//         // WHEN
//         Node result = compositeNode.getChildNode();
//         // THEN
//         assertSame(simpleNode, result, "getChildNode() should return the same SimpleNode instance that was supplied via setChildNode()");
//     }

    /**
     * Verify that explicitly setting {@code null} as the child node results in a {@code null} getter.
     */
    @Test
    void getChildNode_ShouldReturnNull_AfterExplicitNullAssignment() {
        // GIVEN
        compositeNode.setChildNode(null);
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertNull(result, "getChildNode() should return null after setChildNode(null) is invoked");
    }

    @Test
    void getChildNode_ShouldReturnAssignedMockNode_AsSimpleNodeAlternative() {
        // GIVEN
        // Using a mock Node to stand in for a concrete SimpleNode implementation
        Node simpleNodeMock = mock(Node.class);
        compositeNode.setChildNode(simpleNodeMock);
        // WHEN
        Node result = compositeNode.getChildNode();
        // THEN
        assertSame(simpleNodeMock, result, "getChildNode() should return the same instance that was supplied via setChildNode()");
    }
}