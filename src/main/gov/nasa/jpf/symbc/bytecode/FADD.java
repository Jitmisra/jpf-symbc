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
package gov.nasa.jpf.symbc.bytecode;

import gov.nasa.jpf.symbc.SymbolicInstructionFactory;
import gov.nasa.jpf.symbc.numeric.*;
import gov.nasa.jpf.symbc.numeric.FPExpression.FPFormat;
import gov.nasa.jpf.vm.Instruction;
import gov.nasa.jpf.vm.StackFrame;
import gov.nasa.jpf.vm.ThreadInfo;
import gov.nasa.jpf.vm.Types;

public class FADD extends gov.nasa.jpf.jvm.bytecode.FADD {

  @Override
  public Instruction execute (ThreadInfo th) {
	StackFrame sf = th.getModifiableTopFrame();

	Expression sym_v1 = (Expression) sf.getOperandAttr(); 
	float v1 = sf.popFloat();
		
	Expression sym_v2 = (Expression) sf.getOperandAttr();
	float v2 = sf.popFloat();
    
	float r = v1 + v2;
	sf.push( Types.floatToInt(r), false);

	if (SymbolicInstructionFactory.fp) {
		// IEEE 754 mode: build FPBinaryExpression with FLOAT32 format
		FPExpression result = null;
		if (sym_v1 != null) {
			FPExpression fpV1 = toFPExpression(sym_v1, v1);
			if (sym_v2 != null) {
				FPExpression fpV2 = toFPExpression(sym_v2, v2);
				result = new FPBinaryExpression(fpV2, Operator.PLUS, fpV1);
			} else {
				result = new FPBinaryExpression(
					new FPConstant(v2, FPFormat.FLOAT32), Operator.PLUS, fpV1);
			}
		} else if (sym_v2 != null) {
			FPExpression fpV2 = toFPExpression(sym_v2, v2);
			result = new FPBinaryExpression(
				fpV2, Operator.PLUS, new FPConstant(v1, FPFormat.FLOAT32));
		}
		if (result != null && SymbolicInstructionFactory.debugMode) {
			System.out.println("[DEBUG] Created IEEE 754 FP Expression: " + result.stringPC());
		}
		sf.setOperandAttr(result);
	} else {
		// Legacy mode: build RealExpression (backward compatible)
		RealExpression result = null;
		RealExpression rsym_v1 = (sym_v1 instanceof RealExpression) 
			? (RealExpression) sym_v1 : null;
		RealExpression rsym_v2 = (sym_v2 instanceof RealExpression) 
			? (RealExpression) sym_v2 : null;
		if (rsym_v1 != null) {
			if (rsym_v2 != null)
				result = rsym_v2._plus(rsym_v1);
			else
				result = rsym_v1._plus(v2);
		} else if (rsym_v2 != null)
			result = rsym_v2._plus(v1);
		sf.setOperandAttr(result);
	}
	
	return getNext(th);
  }

  /**
   * Converts an Expression attribute to FPExpression.
   * If it is already an FPExpression, cast directly.
   * Otherwise, wrap a concrete value as an FPConstant.
   */
  private FPExpression toFPExpression(Expression expr, float concreteVal) {
	if (expr instanceof FPExpression) {
		return (FPExpression) expr;
	} else if (expr instanceof RealExpression) {
		// Legacy attribute — wrap as constant with concrete value
		return new FPConstant(concreteVal, FPFormat.FLOAT32);
	}
	return new FPConstant(concreteVal, FPFormat.FLOAT32);
  }
}
