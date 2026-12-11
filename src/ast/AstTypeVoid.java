package ast;

import types.Type;
import types.TypeVoid;

public class AstTypeVoid extends AstType
{
	public AstTypeVoid(int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.line = line;
		System.out.print("====================== type -> TYPE_VOID\n");
	}

	// overrides AstNode.semantMe()
	// callers must reject void everywhere except a function's own return type - this node doesn't know its own context, so it can't
	public Type semantMe()
	{
		return TypeVoid.getInstance();
	}

	public void printMe()
	{
		System.out.print("AST NODE TYPE VOID\n");
		AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nVOID");
	}
}
