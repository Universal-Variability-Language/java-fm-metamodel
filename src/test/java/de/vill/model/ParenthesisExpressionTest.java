package de.vill.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.vill.model.building.VariableReference;
import de.vill.model.expression.AddExpression;
import de.vill.model.expression.LiteralExpression;
import de.vill.model.expression.NumberExpression;
import de.vill.model.expression.ParenthesisExpression;

class ParenthesisExpressionTest {

    @Test
    void testGetReferencesWithoutReferences() {
        ParenthesisExpression parenthesisExpression = new ParenthesisExpression(new NumberExpression(2));
        List<VariableReference> references = parenthesisExpression.getReferences();
        assertEquals(List.of(), references);
    }

    @Test
    void testGetReferences() {
        Feature feature = new Feature("A");
        AddExpression addExpression = new AddExpression(new LiteralExpression(feature), new NumberExpression(2));
        ParenthesisExpression parenthesisExpression = new ParenthesisExpression(addExpression);
        List<VariableReference> references = parenthesisExpression.getReferences();
        assertEquals(List.of(feature), references);
    }

}
