package de.vill.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.vill.main.UVLModelFactory;
import de.vill.model.constraint.Constraint;
import de.vill.model.constraint.ExpressionConstraint;
import de.vill.model.expression.DivExpression;
import de.vill.model.expression.Expression;
import de.vill.model.expression.LiteralExpression;
import de.vill.model.expression.ModExpression;
import de.vill.model.expression.NumberExpression;
import de.vill.util.Constants;

class ModExpressionTest {

    private static final String MODEL_WITHOUT_CONSTRAINTS = """
            features
                A
                    or
                        B {Price 7}
                        C {Price 10}
                        D {Price 2.5}
            constraints
            """;

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "17 % 5 == 2",
            "15 % 5 == 0",
            "3 % 5 == 3",
            "0 % 5 == 0",
            "7.5 % 2 == 1.5",
            "7 % 2.5 == 2",
            "-7 % 3 == -1",
            "7 % -3 == 1",
            "-7 % -3 == -1",
            "19 % 7 % 3 == 2",
            "2 + 7 % 3 == 3",
            "10 - 7 % 4 == 7",
            "7 % 3 * 4 == 4",
            "20 / 4 % 3 == 2",
            "(2 + 7) % 3 == 0",
            "1 == 10 % 3",
            "B.Price % 4 == 3",
            "C.Price % B.Price == 3",
            "D.Price % 1 == 0.5",
            "sum(Price) % 6 == 1.5",
            "avg(Price) % 4 == 2.5",
            "17 % 5 != 3",
            "17 % 5 < 3",
            "17 % 5 <= 2",
            "17 % 5 > 1",
            "17 % 5 >= 2"
    })
    void testConstraintEvaluatesToTrue(String constraintText) {
        assertTrue(evaluateConstraint(constraintText));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "17 % 5 == 3",
            "7.5 % 2 == 1",
            "-7 % 3 == 2",
            "7 % -3 == -2",
            "19 % 7 % 3 == 0",
            "2 + 7 % 3 == 0",
            "10 - 7 % 4 == 3",
            "7 % 3 * 4 == 7",
            "20 / 4 % 3 == 20",
            "D.Price % 1 == 0",
            "sum(Price) % 6 == 1",
            "17 % 5 != 2",
            "17 % 5 > 2",
            "17 % 5 >= 3",
            "10 % 0 == 0",
            "10 % 0 != 0",
            "10 % 0 < 1",
            "0 % 0 == 0",
            "B.Price % 0 >= 0"
    })
    void testConstraintEvaluatesToFalse(String constraintText) {
        assertFalse(evaluateConstraint(constraintText));
    }

    @Test
    void testToString() {
        ModExpression modExpression = createModExpression(7, 3);
        assertEquals("7 % 3", modExpression.toString());
    }

    @Test
    void testGetReturnType() {
        ModExpression modExpression = createModExpression(7, 3);
        assertEquals(Constants.NUMBER, modExpression.getReturnType());
    }

    @Test
    void testGetExpressionSubParts() {
        ModExpression modExpression = createModExpression(7, 3);
        List<Expression> expectedSubParts = List.of(new NumberExpression(7), new NumberExpression(3));
        assertEquals(expectedSubParts, modExpression.getExpressionSubParts());
    }

    @Test
    void testReplaceLeftSubPart() {
        ModExpression modExpression = createModExpression(0, 1);
        Expression oldLeftExpression = modExpression.getLeft();
        Expression newLeftExpression = new NumberExpression(2);
        modExpression.replaceExpressionSubPart(oldLeftExpression, newLeftExpression);
        assertSame(newLeftExpression, modExpression.getLeft());
        assertEquals(createModExpression(2, 1), modExpression);
    }

    @Test
    void testReplaceRightSubPart() {
        ModExpression modExpression = createModExpression(0, 1);
        Expression oldRightExpression = modExpression.getRight();
        Expression newRightExpression = new NumberExpression(2);
        modExpression.replaceExpressionSubPart(oldRightExpression, newRightExpression);
        assertSame(newRightExpression, modExpression.getRight());
        assertEquals(createModExpression(0, 2), modExpression);
    }

    @Test
    void testReplaceUnknownSubPart() {
        ModExpression modExpression = createModExpression(0, 1);
        Expression unknownExpression = new NumberExpression(0);
        Expression newExpression = new NumberExpression(3);
        modExpression.replaceExpressionSubPart(unknownExpression, newExpression);
        assertEquals(createModExpression(0, 1), modExpression);
    }

    @Test
    void testEvaluate() {
        ModExpression modExpression = createModExpression(7, 3);
        double result = modExpression.evaluate(Set.of());
        assertEquals(1, result);
    }

    @Test
    void testEqualModExpressionsHaveEqualHashCodes() {
        ModExpression firstModExpression = createModExpression(7, 3);
        ModExpression secondModExpression = createModExpression(7, 3);
        assertEquals(firstModExpression, secondModExpression);
        assertEquals(firstModExpression.hashCode(), secondModExpression.hashCode());
    }

    @Test
    void testNotEqualWithDifferentLeft() {
        assertNotEquals(createModExpression(7, 3), createModExpression(8, 3));
    }

    @Test
    void testNotEqualWithDifferentRight() {
        assertNotEquals(createModExpression(7, 3), createModExpression(7, 4));
    }

    @Test
    void testNotEqualWithSwappedOperands() {
        assertNotEquals(createModExpression(7, 3), createModExpression(3, 7));
    }

    @Test
    void testNotEqualToDivExpressionWithSameOperands() {
        ModExpression modExpression = createModExpression(7, 3);
        DivExpression divExpression = new DivExpression(new NumberExpression(7), new NumberExpression(3));
        assertNotEquals(modExpression, divExpression);
    }

    @Test
    void testCloneIsEqualButNotSame() {
        ModExpression originalModExpression = createModExpression(7, 3);
        ModExpression clonedModExpression = assertInstanceOf(ModExpression.class, originalModExpression.clone());
        assertNotSame(originalModExpression, clonedModExpression);
        assertNotSame(originalModExpression.getLeft(), clonedModExpression.getLeft());
        assertNotSame(originalModExpression.getRight(), clonedModExpression.getRight());
        assertEquals(originalModExpression, clonedModExpression);
    }

    @Test
    void testGetReferencesWithoutReferences() {
        ModExpression modExpression = createModExpression(7, 3);
        assertEquals(List.of(), modExpression.getReferences());
    }

    @Test
    void testGetReferences() {
        Feature leftFeature = new Feature("B");
        Feature rightFeature = new Feature("C");
        ModExpression modExpression = new ModExpression(new LiteralExpression(leftFeature), new LiteralExpression(rightFeature));
        assertEquals(List.of(leftFeature, rightFeature), modExpression.getReferences());
    }

    private boolean evaluateConstraint(String constraintText) {
        FeatureModel featureModel = parseModel(constraintText);
        ExpressionConstraint expressionConstraint = getExpressionConstraint(featureModel);
        Set<Feature> selectedFeatures = getFeatures(featureModel);
        return expressionConstraint.evaluate(selectedFeatures);
    }

    private ModExpression createModExpression(double leftNumber, double rightNumber) {
        NumberExpression leftExpression = new NumberExpression(leftNumber);
        NumberExpression rightExpression = new NumberExpression(rightNumber);
        return new ModExpression(leftExpression, rightExpression);
    }

    private FeatureModel parseModel(String constraintText) {
        String modelText = MODEL_WITHOUT_CONSTRAINTS + "    " + constraintText;
        UVLModelFactory factory = new UVLModelFactory();
        return factory.parse(modelText);
    }

    private ExpressionConstraint getExpressionConstraint(FeatureModel featureModel) {
        List<Constraint> constraints = featureModel.getOwnConstraints();
        assertEquals(1, constraints.size());
        Constraint constraint = constraints.get(0);
        return assertInstanceOf(ExpressionConstraint.class, constraint);
    }

    private Set<Feature> getFeatures(FeatureModel featureModel) {
        Map<String, Feature> featureMap = featureModel.getFeatureMap();
        Collection<Feature> features = featureMap.values();
        return new HashSet<Feature>(features);
    }

}
