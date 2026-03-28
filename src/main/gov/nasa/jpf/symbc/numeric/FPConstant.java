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
 * An FP constant value in the IEEE 754 expression hierarchy.
 * 
 * Analogous to {@link RealConstant} but typed with an explicit {@link FPFormat}.
 * Translates to Z3: {@code ctx.mkFPNumeral(value, fpSort)}
 */
public class FPConstant extends FPExpression {

	public double value;

	public FPConstant(double value, FPFormat format) {
		super(format);
		this.value = value;
	}

	/** Convenience: create a FLOAT32 constant from a float literal */
	public FPConstant(float value) {
		super(FPFormat.FLOAT32);
		this.value = value;
	}

	/** Convenience: create a FLOAT64 constant from a double literal */
	public FPConstant(double value) {
		super(FPFormat.FLOAT64);
		this.value = value;
	}

	@Override
	public double solution() {
		return value;
	}

	@Override
	public void getVarsVals(Map<String, Object> varsVals) {
		// constants have no variables
	}

	@Override
	public String stringPC() {
		return "FP_CONST_" + value;
	}

	@Override
	public String toString() {
		return "FP_CONST_" + value;
	}

	@Override
	public String prefix_notation() {
		String stringValue = Double.toString(value);
		if (stringValue.contains("E")) {
			int exp = Integer.valueOf(
				stringValue.substring(stringValue.indexOf("E") + 1));
			if (exp < 0) {
				stringValue = String.format("%."
					+ (stringValue.indexOf("E") - stringValue.indexOf(".") - 1 - exp)
					+ "f", value);
			} else {
				stringValue = String.format("%."
					+ Math.max(0, (stringValue.indexOf("E")
						- stringValue.indexOf(".") - 1 - exp))
					+ "f", value);
			}
		}
		return stringValue;
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof FPConstant)) return false;
		FPConstant other = (FPConstant) o;
		// Use Double.compare to correctly handle NaN and ±0.0
		return Double.compare(this.value, other.value) == 0
			&& this.format == other.format;
	}

	@Override
	public int hashCode() {
		return Double.hashCode(value) ^ format.hashCode();
	}

	@Override
	public void accept(ConstraintExpressionVisitor visitor) {
		visitor.preVisit(this);
		visitor.postVisit(this);
	}

	@Override
	public int compareTo(Expression expr) {
		if (expr instanceof FPConstant) {
			return Double.compare(value, ((FPConstant) expr).value);
		} else {
			return getClass().getCanonicalName().compareTo(
				expr.getClass().getCanonicalName());
		}
	}
}
