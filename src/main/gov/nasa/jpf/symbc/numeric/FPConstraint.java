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

/**
 * A constraint between two {@link FPExpression}s.
 * 
 * Analogous to {@link RealConstraint} but for IEEE 754 floating-point theory.
 * When translated to Z3, uses fp.gt, fp.lt, fp.eq, fp.geq, fp.leq
 * instead of real-valued comparisons.
 *
 * Key semantic difference: FP equality ({@code fp.eq}) treats NaN != NaN,
 * unlike real equality. The solver adapter must use {@code mkFPEq} (not
 * generic {@code mkEq}) for comparisons involving FPExpression.
 */
public class FPConstraint extends Constraint {

	public FPConstraint(FPExpression left, Comparator comp, FPExpression right) {
		super(left, comp, right);
	}

	public FPConstraint(FPConstraint fc) {
		super(fc.getLeft(), fc.getComparator(), fc.getRight());
	}

	@Override
	public FPExpression getLeft() {
		return (FPExpression) super.getLeft();
	}

	@Override
	public FPExpression getRight() {
		return (FPExpression) super.getRight();
	}

	@Override
	public String toString() {
		return super.toString();
	}

	@Override
	public FPConstraint not() {
		return new FPConstraint(getLeft(), getComparator().not(), getRight());
	}
}
