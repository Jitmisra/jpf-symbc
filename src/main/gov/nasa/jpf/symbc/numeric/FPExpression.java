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
 * Abstract base class for IEEE 754 floating-point symbolic expressions.
 * 
 * This is a sibling of {@link RealExpression}, NOT a subclass, to ensure
 * clean solver dispatch (FPExpression -> Z3 QF_FP) and backward compatibility
 * (RealExpression -> Z3 QF_NRA unchanged).
 * 
 * Activated when symbolic.fp = true in JPF configuration.
 * 
 * @see RealExpression
 */
public abstract class FPExpression extends Expression {

	/**
	 * IEEE 754 floating-point formats supported by this expression hierarchy.
	 * FLOAT32 corresponds to Java's {@code float} (8-bit exponent, 24-bit significand).
	 * FLOAT64 corresponds to Java's {@code double} (11-bit exponent, 53-bit significand).
	 */
	public enum FPFormat {
		FLOAT32(8, 24),
		FLOAT64(11, 53);

		private final int exponentBits;
		private final int significandBits;

		FPFormat(int exponentBits, int significandBits) {
			this.exponentBits = exponentBits;
			this.significandBits = significandBits;
		}

		public int getExponentBits() { return exponentBits; }
		public int getSignificandBits() { return significandBits; }
	}

	/**
	 * IEEE 754 rounding modes. RNE is the JVM default for arithmetic;
	 * RTZ is used for float-to-integer casts (F2I, D2I, etc.).
	 */
	public enum FPRoundingMode {
		RNE,  // Round to Nearest, ties to Even (JVM arithmetic default)
		RTZ,  // Round Toward Zero (JVM float-to-int cast)
		RTP,  // Round Toward Positive
		RTN   // Round Toward Negative
	}

	protected FPFormat format;
	protected FPRoundingMode roundingMode;

	protected FPExpression(FPFormat format) {
		this.format = format;
		this.roundingMode = FPRoundingMode.RNE; // JVM default
	}

	protected FPExpression(FPFormat format, FPRoundingMode roundingMode) {
		this.format = format;
		this.roundingMode = roundingMode;
	}

	public FPFormat getFormat() { return format; }
	public FPRoundingMode getRoundingMode() { return roundingMode; }

	/**
	 * Returns the concrete solution value after solver has found a model.
	 * Subclasses override to return their specific solution.
	 */
	public double solution() {
		throw new RuntimeException(
			"## Error: FPExpression solution request error: " + this);
	}
}
