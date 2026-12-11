package ast;

import types.Type;
import types.TypeFunction;
import symboltable.SymbolTable;

public class AstVarSimple extends AstVar
{
	/************************/
	/* simple variable name */
	/************************/
	public String name;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstVarSimple(String name, int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.format("====================== var -> ID( %s )\n",name);

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.name = name;
		this.line = line;
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		// a type name (class/array) used where a variable is expected is illegal -
		// same exclusivity principle as findType(), from the other direction
		if (SymbolTable.getInstance().findType(name) != null)
			throw new SemanticException(name + " is a type, not a variable", line);

		Type t = SymbolTable.getInstance().find(name);
		if (t == null)
			throw new SemanticException("undefined variable: " + name, line);

		// L has no first-class functions (2.1) - a function/method name by itself,
		// without a call, is never a valid value
		if (t instanceof TypeFunction)
			throw new SemanticException(name + " is a function, not a variable", line);

		return t;
	}

	/**************************************************/
	/* The printing message for a simple var AST node */
	/**************************************************/
	public void printMe()
	{
		/**********************************/
		/* AST NODE TYPE = AST SIMPLE VAR */
		/**********************************/
		System.out.format("AST NODE SIMPLE VAR( %s )\n",name);

		/*********************************/
		/* Print to AST GRAPHVIZ DOT file */
		/*********************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("SIMPLE\nVAR\n(%s)",name));
	}
}
