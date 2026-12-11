package ast;

import types.Type;
import types.TypeInt;
import types.TypeString;

public class AstExpBinop extends AstExp
{
	//the op codes, are from CUP_FILE.cup: 0=+ 1=- 2=* 3=/ 4=< 5=> 6== 7=and 8=or
	private static final int OP_PLUS = 0;
	private static final int OP_DIVIDE = 3;
	private static final int OP_EQ = 6;   // "=" is equality testing, not a plain binary op
	int op;
	public AstExp left;
	public AstExp right;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpBinop(AstExp left, AstExp right, int op, int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.print("====================== exp -> exp BINOP exp\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.left = left;
		this.right = right;
		this.op = op;
		this.line = line;
	}
	
	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		Type leftType = left.semantMe();
		Type rightType = right.semantMe();

		if (op == OP_EQ)
		{
			if (!leftType.isComparableTo(rightType))
				throw new SemanticException("incomparable types in equality test", line);
			return TypeInt.getInstance();
		}

		// + also allowed between two strings; every other op requires int on both sides
		if (op == OP_PLUS && leftType == TypeString.getInstance() && rightType == TypeString.getInstance())
			return TypeString.getInstance();

		if (leftType != TypeInt.getInstance() || rightType != TypeInt.getInstance())
			throw new SemanticException("binary operator requires int operands", line);

		// division by a constant (literal) zero
		if (op == OP_DIVIDE && right instanceof AstExpInt && ((AstExpInt) right).value == 0)
			throw new SemanticException("division by constant zero", line);

		return TypeInt.getInstance();
	}

	/*************************************************/
	/* The printing message for a binop exp AST node */
	/*************************************************/
	public void printMe()
	{
		String sop="";
		
		/*********************************/
		/* CONVERT op to a printable sop */
		/*********************************/
		if (op == 0) {sop = "+";}
		if (op == 1) {sop = "-";}
		
		/*************************************/
		/* AST NODE TYPE = AST BINOP EXP */
		/*************************************/
		System.out.print("AST NODE BINOP EXP\n");

		/**************************************/
		/* RECURSIVELY PRINT left + right ... */
		/**************************************/
		if (left != null) left.printMe();
		if (right != null) right.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("BINOP(%s)",sop));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (left  != null) AstGraphviz.getInstance().logEdge(serialNumber,left.serialNumber);
		if (right != null) AstGraphviz.getInstance().logEdge(serialNumber,right.serialNumber);
	}
}
