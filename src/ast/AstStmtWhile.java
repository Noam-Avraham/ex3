package ast;

import types.Type;
import types.TypeInt;
import symboltable.SymbolTable;

public class AstStmtWhile extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtWhile(AstExp cond, AstStmtList body, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.cond = cond;
		this.body = body;
		this.line = line;
		System.out.print("====================== stmt -> WHILE LPAREN exp RPAREN LBRACE stmts RBRACE\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		Type condType = cond.semantMe();
		if (condType != TypeInt.getInstance())
			throw new SemanticException("while condition must be of type int", line);

		SymbolTable.getInstance().beginScope();
		body.semantMe();
		SymbolTable.getInstance().endScope();

		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE WHILE STMT\n");

		cond.printMe();
		body.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "WHILE\n");
		AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
	}
}