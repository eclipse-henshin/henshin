/**
 * <copyright>
 * Copyright (c) 2026 Henshin developers. All rights reserved.
 * This program and the accompanying materials are made available
 * under the terms of the Eclipse Public License v1.0 which
 * accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * </copyright>
 */
package org.eclipse.emf.henshin.tests.basic;

import java.util.HashMap;

import org.eclipse.emf.common.util.BasicDiagnostic;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.henshin.model.AttributeCondition;
import org.eclipse.emf.henshin.model.HenshinFactory;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.util.HenshinValidator;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests that validating JavaScript expressions checks their syntax without
 * executing them. Validation runs automatically, for example when a diagram is
 * opened, so it must never run code contained in a model.
 */
public class ExpressionValidationTest {

	private static final String PROPERTY = "henshin.tests.expressionValidation.executed";

	@Before
	@After
	public void clearProperty() {
		System.clearProperty(PROPERTY);
	}

	@Test
	public void testValidExpressionIsAccepted() {
		Diagnostic result = validateCondition("1 + 1 == 2");
		Assert.assertEquals(Diagnostic.OK, result.getSeverity());
	}

	@Test
	public void testSyntaxErrorIsReported() {
		Diagnostic result = validateCondition("1 +");
		Assert.assertEquals(Diagnostic.ERROR, result.getSeverity());
	}

	@Test
	public void testExpressionIsNotExecuted() {
		validateCondition("true");
		validateCondition("java.lang.System.setProperty('" + PROPERTY + "', 'true')");
		Assert.assertNull("Validation executed the expression", System.getProperty(PROPERTY));
	}

	@Test
	public void testCodeAfterTheExpressionIsNotExecuted() {
		// The expression closes the function that the validator wraps it in, and adds
		// a statement at the top level of the script
		Diagnostic result = validateCondition("true; } java.lang.System.setProperty('" + PROPERTY
				+ "', 'true'); function dummy() { return true");
		Assert.assertNull("Validation executed code from the expression", System.getProperty(PROPERTY));
		Assert.assertEquals(Diagnostic.OK, result.getSeverity());
	}

	private static Diagnostic validateCondition(String conditionText) {
		Rule rule = HenshinFactory.eINSTANCE.createRule("rule");
		AttributeCondition condition = HenshinFactory.eINSTANCE.createAttributeCondition();
		condition.setName("condition");
		condition.setConditionText(conditionText);
		rule.getAttributeConditions().add(condition);

		BasicDiagnostic diagnostics = new BasicDiagnostic();
		HenshinValidator.INSTANCE.validateAttributeCondition_conditionValidJavaScript(condition, diagnostics,
				new HashMap<Object, Object>());
		return diagnostics;
	}
}
