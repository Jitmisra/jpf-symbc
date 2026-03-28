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
 * A symbolic float variable in the IEEE 754 FP expression hierarchy.
 * 
 * Analogous to {@link SymbolicReal} but produces FP-theory (QF_FP) constraints
 * instead of real-number (QF_NRA) constraints.
 * 
 * Translates to Z3: {@code ctx.mkConst("x", ctx.mkFPSort(8, 24))}
 */
public class SymbolicFloat extends FPExpression {

	public static final float UNDEFINED = Float.MIN_VALUE;

	public float _min = -Float.MAX_VALUE;
	public float _max = Float.MAX_VALUE;
	public float solution = UNDEFINED;

	int unique_id;

	private String name;

	public SymbolicFloat() {
		super(FPFormat.FLOAT32);
		unique_id = MinMax.UniqueId++;
		name = "FP32_" + hashCode();
	}

	public SymbolicFloat(String s) {
		super(FPFormat.FLOAT32);
		unique_id = MinMax.UniqueId++;
		name = s;
	}

	public SymbolicFloat(String s, float min, float max) {
		super(FPFormat.FLOAT32);
		unique_id = MinMax.UniqueId++;
		name = s;
		_min = min;
		_max = max;
	}

	public String getName() {
		return (name != null) ? name : "FP32_" + hashCode();
	}

	@Override
	public String stringPC() {
		return (name != null) ? name : "FP32_" + hashCode();
	}

	@Override
	public String toString() {
		if (!PathCondition.flagSolved) {
			return (name != null) ? name : "FP32_" + hashCode();
		} else {
			return (name != null) ? name + "[" + solution + "]"
				: "FP32_" + hashCode() + "[" + solution + "]";
		}
	}

	@Override
	public String prefix_notation() {
		return (name != null) ? name : "FP32_" + hashCode();
	}

	@Override
	public double solution() {
		if (PathCondition.flagSolved) {
			return solution;
		} else {
			throw new RuntimeException("## Error: PC not solved!");
		}
	}

	@Override
	public void getVarsVals(Map<String, Object> varsVals) {
		varsVals.put(name, solution);
	}

	@Override
	public boolean equals(Object o) {
		return (o instanceof SymbolicFloat) &&
			(this.unique_id == ((SymbolicFloat) o).unique_id);
	}

	@Override
	public int hashCode() {
		return unique_id;
	}

	@Override
	public void accept(ConstraintExpressionVisitor visitor) {
		visitor.preVisit(this);
		visitor.postVisit(this);
	}

	@Override
	public int compareTo(Expression expr) {
		if (expr instanceof SymbolicFloat) {
			SymbolicFloat e = (SymbolicFloat) expr;
			return Integer.compare(unique_id, e.unique_id);
		} else {
			return getClass().getCanonicalName().compareTo(
				expr.getClass().getCanonicalName());
		}
	}
}
