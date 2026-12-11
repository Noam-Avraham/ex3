package ast;

import types.Type;

public abstract class AstNode
{
	/*******************************************/
	/* The serial number is for debug purposes */
	/* In particular, it can help in creating  */
	/* a graphviz dot format of the AST ...    */
	/*******************************************/
	public int serialNumber;

	/*******************************************************/
	/* Source line where this construct's derivation rule   */
	/* was reduced, for semantic-error reporting in ex3.    */
	/*******************************************************/
	public int line;

	/***********************************************/
	/* The default message for an unknown AST node */
	/***********************************************/
	public void printMe()
	{
		System.out.print("AST NODE UNKNOWN\n");
	}

	// semantic check for this node, recursing into children. returns the node's
	// Type for expressions/variables/types; null for statements/declarations.
	// throws SemanticException on any rule violation.
	// every concrete AST class overrides this; this default is only ever reached
	// if a new AST class is added without one.

	// throws a plain RuntimeException, not SemanticException - Main's
	// catch treats any SemanticException as a real, expected rule violation and
	// writes ERROR(line) for it. Using SemanticException here would make an
	// unimplemented node look like a legitimate semantic error instead of
	// surfacing as a crash during development.
	public Type semantMe()
	{
		throw new RuntimeException("semantMe() not implemented for " + this.getClass().getName());
	}
}
