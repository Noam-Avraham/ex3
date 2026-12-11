package ast;

import types.Type;
import types.TypeVoid;

public class AstStmtReturn extends AstStmt
{
	public AstExp exp;   // nullable — null means bare "return;"

	public AstStmtReturn(AstExp exp, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.exp = exp;
		this.line = line;

		if (exp == null)
			System.out.print("====================== stmt -> RETURN SEMICOLON\n");
		else
			System.out.print("====================== stmt -> RETURN exp SEMICOLON\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		Type expectedReturnType = AstFuncDec.currentReturnType;

		if (exp == null)
		{
			// returrn without a value is only allowed in void func
			if (expectedReturnType != TypeVoid.getInstance())
				throw new SemanticException("non-void function must return a value", line);
		}
		else
		{
			if (expectedReturnType == TypeVoid.getInstance())
				throw new SemanticException("void function cannot return a value", line);

			Type expType = exp.semantMe();
			if (!expectedReturnType.isAssignableFrom(expType))
				throw new SemanticException("return type mismatch", line);
		}

		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE RETURN STMT\n");
		if (exp != null) exp.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "RETURN");
		if (exp != null) AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
	}
}
