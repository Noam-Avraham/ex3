package ast;

import types.Type;

public class AstStmtCall extends AstStmt
{
	public AstCallExp call;

	public AstStmtCall(AstCallExp call, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.call = call;
		this.line = line;
		System.out.print("====================== stmt -> callExp SEMICOLON\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		call.semantMe();   // discard the return value because a call used as a statement
		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE CALL STMT\n");
		call.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "CALL\nSTMT");
		AstGraphviz.getInstance().logEdge(serialNumber, call.serialNumber);
	}
}
