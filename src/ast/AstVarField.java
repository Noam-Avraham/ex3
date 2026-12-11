package ast;

import types.Type;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeFunction;

public class AstVarField extends AstVar
{
	public AstVar var;
	public String fieldName;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstVarField(AstVar var, String fieldName, int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.format("====================== var -> var DOT ID( %s )\n",fieldName);

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.var = var;
		this.fieldName = fieldName;
		this.line = line;
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		Type varType = var.semantMe();
		if (!(varType instanceof TypeClass))
			throw new SemanticException("left side of '.' must be a class type", line);

		TypeClassVarDec member = ((TypeClass) varType).findMember(fieldName);
		if (member == null)
			throw new SemanticException("undefined member: " + fieldName, line);

		// v.f (no parens) accesses a field only - a method name used this way
		// has no value either, same "no first-class functions" reasoning as AstVarSimple
		if (member.t instanceof TypeFunction)
			throw new SemanticException(fieldName + " is a method, not a field", line);

		return member.t;
	}

	/*************************************************/
	/* The printing message for a field var AST node */
	/*************************************************/
	public void printMe()
	{
		/*********************************/
		/* AST NODE TYPE = AST FIELD VAR */
		/*********************************/
		System.out.print("AST NODE FIELD VAR\n");

		/**********************************************/
		/* RECURSIVELY PRINT VAR, then FIELD NAME ... */
		/**********************************************/
		if (var != null) var.printMe();
		System.out.format("FIELD NAME( %s )\n",fieldName);

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("FIELD\nVAR\n...->%s",fieldName));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber,var.serialNumber);
	}
}
