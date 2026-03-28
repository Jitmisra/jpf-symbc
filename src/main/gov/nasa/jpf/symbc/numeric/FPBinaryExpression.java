/*
 * Copyright (C) 2014, United States Government, as represented by the
 * Administrator of the National Aeronautics and Space Administration.
 * All rights reserved.
 *
 * Symbolic Pathfinder (jpf-symbc) is licensed under the Apache License, 
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 * 
 *        http://www.apache.org/licenses/LICENSE-2.0. 
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and 
 * limitations under the License.
 */

package gov.nasa.jpf.symbc.numeric;

import java.util.Map;

/**
 * Represents a binary floating-point operation (fp.add, fp.sub, fp.mul, fp.div, fp.rem).
 * 
 * Each operation carries the IEEE 754 rounding mode (default RNE) and FP format.
 * Translates to Z3 calls like {@code ctx.mkFPAdd(rne, left, right)}.
 *
 * Modeled after {@link BinaryRealExpression} but produces FP-theory constraints.
 */
public class FPBinaryExpression extends FPExpression {

	private FPExpression left;
	private Operator op;
	private FPExpression right;

	public FPBinaryExpression(FPExpression left, Operator op, FPExpression right) {
		super(left.getFormat()); // inherit format from left operand
		this.left = left;
		this.op = op;
		this.right = right;
	}

	public FPBinaryExpression(FPExpression left, Operator op, FPExpression right,
	                          FPRoundingMode roundingMode) {
		super(left.getFormat(), roundingMode);
		this.left = left;
		this.op = op;
		this.right = right;
	}

	public FPExpression getLeft() { return left; }
	public Operator getOp() { return op; }
	public FPExpression getRight() { return right; }

	@Override
	public double solution() {
		double l = left.solution();
		double r = right.solution();
		switch (op) {
			case PLUS:  return l + r;
			case MINUS: return l - r;
			case MUL:   return l * r;
			case DIV:   return l / r; // IEEE 754: div by zero → ±Infinity, not exception
			case REM:   return l % r; // IEEE 754 remainder
			default:
				throw new RuntimeException(
					"## Error: FPBinaryExpression solution: " + l + " " + op + " " + r);
		}
	}

	@Override
	public void getVarsVals(Map<String, Object> varsVals) {
		left.getVarsVals(varsVals);
		right.getVarsVals(varsVals);
	}

	@Override
	public String stringPC() {
		return "(fp." + opToFPName() + " " + roundingMode + " "
			+ left.stringPC() + " " + right.stringPC() + ")";
	}

	@Override
	public String toString() {
		return "(" + left.toString() + op.toString() + right.toString() + ")";
	}

	@Override
	public String prefix_notation() {
		return "(fp." + opToFPName() + " " + roundingMode + " "
			+ left.prefix_notation() + " " + right.prefix_notation() + ")";
	}

	// Maps SPF Operator to SMT-LIB2 fp operation name
	private String opToFPName() {
		switch (op) {
			case PLUS:  return "add";
			case MINUS: return "sub";
			case MUL:   return "mul";
			case DIV:   return "div";
			case REM:   return "rem";
			default:    return op.toString().trim().toLowerCase();
		}
	}

	@Override
	public void accept(ConstraintExpressionVisitor visitor) {
		visitor.preVisit(this);
		left.accept(visitor);
		right.accept(visitor);
		visitor.postVisit(this);
	}

	@Override
	public int compareTo(Expression expr) {
		if (expr instanceof FPBinaryExpression) {
			FPBinaryExpression e = (FPBinaryExpression) expr;
			int r = op.compareTo(e.op);
			if (r == 0) {
				r = left.compareTo(e.left);
			}
			if (r == 0) {
				r = right.compareTo(e.right);
			}
			return r;
		} else {
			return getClass().getCanonicalName().compareTo(
				expr.getClass().getCanonicalName());
		}
	}
}
