package ast;

import types.Type;
import types.TypeInt;
import symboltable.SymbolTable;

public class AstStmtIf extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;
	public AstStmtList elseBody;   // null = no else branch

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtIf(AstExp cond, AstStmtList body, AstStmtList elseBody, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.cond = cond;
		this.body = body;
		this.elseBody = elseBody;
		this.line = line;

		if (elseBody == null)
			System.out.print("====================== stmt -> IF LPAREN exp RPAREN LBRACE stmts RBRACE\n");
		else
			System.out.print("====================== stmt -> IF LPAREN exp RPAREN LBRACE stmts RBRACE ELSE LBRACE stmts RBRACE\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		Type condType = cond.semantMe();
		if (condType != TypeInt.getInstance())
			throw new SemanticException("if condition must be of type int", line);

		// if/else each get their own block scope
		SymbolTable.getInstance().beginScope();
		body.semantMe();
		SymbolTable.getInstance().endScope();

		if (elseBody != null)
		{
			SymbolTable.getInstance().beginScope();
			elseBody.semantMe();
			SymbolTable.getInstance().endScope();
		}

		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE IF STMT\n");

		cond.printMe();
		body.printMe();
		if (elseBody != null) elseBody.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "IF\n");
		AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
		if (elseBody != null) AstGraphviz.getInstance().logEdge(serialNumber, elseBody.serialNumber);
	}
}